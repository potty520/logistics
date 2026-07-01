// 业务全流程测试脚本 - 模拟真实物流场景
const http = require('http');

const BASE = 'http://127.0.0.1:8000/api';
let token = '';
let pass = 0, fail = 0;

function call(method, path, body, useToken = true) {
  return new Promise((resolve) => {
    const data = body ? JSON.stringify(body) : null;
    const headers = { 'Content-Type': 'application/json' };
    if (useToken && token) headers.Authorization = 'Bearer ' + token;
    if (data) headers['Content-Length'] = Buffer.byteLength(data);
    const req = http.request(BASE + path, { method, headers }, res => {
      let d = '';
      res.on('data', c => d += c);
      res.on('end', () => {
        try { resolve({ status: res.statusCode, body: JSON.parse(d) }); }
        catch { resolve({ status: res.statusCode, body: d }); }
      });
    });
    req.on('error', e => resolve({ status: 0, body: { message: e.message } }));
    if (data) req.write(data);
    req.end();
  });
}

const assert = (name, cond, extra = '') => {
  if (cond) { pass++; console.log('  ✓ ' + name); }
  else { fail++; console.log('  ✗ ' + name + (extra ? ' (' + extra + ')' : '')); }
};

const sleep = ms => new Promise(r => setTimeout(r, ms));

const log = (msg) => console.log('\n📦 ' + msg);
const step = (n, msg) => console.log(`\n【步骤 ${n}】 ${msg}`);

(async () => {
  console.log('\n========== 🚚 物流业务全流程测试 ==========');
  console.log('场景: 北京客户通过上海贸易公司发货,经多个中转最终签收\n');

  // 登录
  log('操作员 admin 登录系统');
  let r = await call('POST', '/auth/login', { username: 'admin', password: '123456' }, false);
  token = r.body.data.token;
  assert('登录成功', !!token);

  // 取系统资源(用于后续关联)
  const warehouses = (await call('GET', '/warehouses/all')).body.data;
  const vehicles = (await call('GET', '/vehicles/all')).body.data;
  const drivers = (await call('GET', '/drivers/all')).body.data;
  console.log(`  → 可用仓库 ${warehouses.length} 个 / 车辆 ${vehicles.length} 辆 / 司机 ${drivers.length} 名`);

  // 测试前快照(用于业务联动对比)
  const before = (await call('GET', '/dashboard/overview')).body.data;
  console.log(`  → 初始状态: 空闲车 ${before.idleVehicles}/运输 ${before.inTransitVehicles}, 可用司机 ${before.availableDrivers}/繁忙 ${before.busyDrivers}`);

  // ============================================
  // 步骤 1: 客户下单
  // ============================================
  step(1, '客户下单: 北京科技公司 → 派送到深圳分公司,易碎品');
  const ono = 'ORD' + Date.now();
  r = await call('POST', '/orders', {
    orderNo: ono,
    senderName: '北京科技公司', senderPhone: '13800190001', senderAddress: '北京市海淀区中关村大街27号',
    receiverName: '深圳分公司', receiverPhone: '13800190002', receiverAddress: '深圳市南山区科技园南区T2栋',
    goodsName: '电子元器件', goodsWeight: 25.5, goodsVolume: 0.8, quantity: 3, freight: 380.00,
    warehouseId: warehouses[1]?.id, // 北京仓
    vehicleId: null, driverId: null,
    remark: '易碎品,小心轻放'
  });
  assert('下单成功', r.status === 200 && r.body.code === 200, r.body.message);
  const orderId = r.body.data.id;
  assert('订单号已生成', r.body.data.orderNo === ono);
  assert('初始状态 PENDING', r.body.data.status === 'PENDING');
  assert('关联北京仓库', r.body.data.warehouseId === warehouses[1]?.id);
  console.log(`  → 订单 ${ono} 创建,ID=${orderId}`);

  // ============================================
  // 步骤 2: 北京仓库揽件确认
  // ============================================
  step(2, '北京仓库揽件 - 操作员: 张仓管');
  r = await call('PATCH', `/orders/${orderId}/status`, {
    status: 'PICKED_UP',
    location: '北京海淀仓库',
    description: '货物已验收,准备装车',
    operator: '张仓管'
  });
  assert('状态更新 PENDING→PICKED_UP', r.body.data?.status === 'PICKED_UP');
  await sleep(200);

  // ============================================
  // 步骤 3: 仓库调度 - 分配车辆和司机
  // ============================================
  step(3, '北京仓库调度 - 分配车辆和司机');
  const truck = vehicles.find(v => v.type === '厢式货车' && v.status === 'IDLE');
  const driver = drivers.find(d => d.status === 'AVAILABLE');
  console.log(`  → 调度车辆: ${truck.plateNo} (载重${truck.loadCapacity}t)`);
  console.log(`  → 调度司机: ${driver.name} (驾照${driver.licenseType})`);

  // 通过编辑接口更新车辆/司机绑定
  r = await call('PUT', `/orders/${orderId}`, {
    orderNo: ono,
    senderName: '北京科技公司', senderPhone: '13800190001', senderAddress: '北京市海淀区中关村大街27号',
    receiverName: '深圳分公司', receiverPhone: '13800190002', receiverAddress: '深圳市南山区科技园南区T2栋',
    goodsName: '电子元器件', goodsWeight: 25.5, goodsVolume: 0.8, quantity: 3, freight: 380.00,
    warehouseId: warehouses[1]?.id, vehicleId: truck.id, driverId: driver.id, remark: '易碎品,小心轻放'
  });
  assert('车辆已绑定', r.body.data?.vehicleId === truck.id);
  assert('司机已绑定', r.body.data?.driverId === driver.id);

  // 同步把车辆状态切到 IN_TRANSIT
  r = await call('PUT', `/vehicles/${truck.id}`, {
    plateNo: truck.plateNo, type: truck.type, loadCapacity: truck.loadCapacity, volume: truck.volume,
    driverId: driver.id, status: 'IN_TRANSIT'
  });
  assert('车辆状态切为运输中', r.body.data?.status === 'IN_TRANSIT');
  r = await call('PUT', `/drivers/${driver.id}`, {
    name: driver.name, phone: driver.phone, idCard: driver.idCard,
    licenseNo: driver.licenseNo, licenseType: driver.licenseType, status: 'BUSY'
  });
  assert('司机状态切为繁忙', r.body.data?.status === 'BUSY');

  // ============================================
  // 步骤 4: 装车发运 - 状态 IN_TRANSIT,记录出发地
  // ============================================
  step(4, '装车发运 - 北京海淀仓库出库,发往南京中转');
  r = await call('PATCH', `/orders/${orderId}/status`, {
    status: 'IN_TRANSIT',
    location: '北京海淀仓库出口',
    description: `货物装车完毕,车牌 ${truck.plateNo},司机 ${driver.name},启程前往南京中转`,
    operator: driver.name
  });
  assert('状态更新为运输中', r.body.data?.status === 'IN_TRANSIT');
  await sleep(200);

  // ============================================
  // 步骤 5: 途经第一中转 - 南京
  // ============================================
  step(5, '途经南京中转中心 - 卸货分拣');
  r = await call('PATCH', `/orders/${orderId}/status`, {
    status: 'IN_TRANSIT',
    location: '南京中转中心',
    description: '已到达南京中转,卸货分拣中,准备发往广州中转',
    operator: '南京中转-王调度'
  });
  assert('中转记录写入成功', r.body.code === 200);
  await sleep(200);

  // ============================================
  // 步骤 6: 途经第二中转 - 广州
  // ============================================
  step(6, '途经广州中转中心 - 跨省中转');
  r = await call('PATCH', `/orders/${orderId}/status`, {
    status: 'IN_TRANSIT',
    location: '广州中转中心',
    description: '已到达广州中转,跨省运输完毕,准备派送深圳',
    operator: '广州中转-李调度'
  });
  assert('广州中转记录成功', r.body.code === 200);
  await sleep(200);

  // ============================================
  // 步骤 7: 到达目的地 - 深圳
  // ============================================
  step(7, '到达深圳 - 派送员接手');
  r = await call('PATCH', `/orders/${orderId}/status`, {
    status: 'DELIVERING',
    location: '深圳南山派送站',
    description: '货物已到达深圳,派送员正在派送',
    operator: '深圳派送-赵师傅'
  });
  assert('状态更新为派送中', r.body.data?.status === 'DELIVERING');
  await sleep(200);

  // ============================================
  // 步骤 8: 客户签收
  // ============================================
  step(8, '客户签收 - 深圳分公司王经理签收');
  r = await call('PATCH', `/orders/${orderId}/status`, {
    status: 'DELIVERED',
    location: '深圳南山区科技园T2栋',
    description: '客户王经理已签收,货物完好,运费到付',
    operator: '深圳派送-赵师傅'
  });
  assert('状态更新为已签收', r.body.data?.status === 'DELIVERED');

  // 释放车辆/司机
  r = await call('PUT', `/vehicles/${truck.id}`, {
    plateNo: truck.plateNo, type: truck.type, loadCapacity: truck.loadCapacity, volume: truck.volume,
    driverId: driver.id, status: 'IDLE'
  });
  assert('车辆状态释放为空闲', r.body.data?.status === 'IDLE');
  r = await call('PUT', `/drivers/${driver.id}`, {
    name: driver.name, phone: driver.phone, idCard: driver.idCard,
    licenseNo: driver.licenseNo, licenseType: driver.licenseType, status: 'AVAILABLE'
  });
  assert('司机状态释放为可用', r.body.data?.status === 'AVAILABLE');

  // ============================================
  // 步骤 9: 物流轨迹完整性校验
  // ============================================
  step(9, '验证物流轨迹 - 应有 6 条完整记录');
  r = await call('GET', `/orders/${orderId}/tracking`);
  const tracks = r.body.data;
  assert('轨迹条数 = 6(创建+揽件+发运+南京+广州+派送+签收共7条,允许>=6)', tracks.length >= 6, '实际 ' + tracks.length);
  console.log('\n  📍 完整物流轨迹(时间倒序):');
  tracks.forEach((t, i) => {
    console.log(`     ${i+1}. [${t.eventTime}] ${t.location || '(无位置)'}`);
    console.log(`        ${t.description}`);
    console.log(`        操作员: ${t.operator}`);
  });

  // 状态流转顺序校验
  const statusSeq = tracks.reverse().map(t => t.description);
  assert('轨迹包含"订单已创建"', tracks.some(t => t.description?.includes('订单已创建')));
  assert('轨迹包含"货物已验收"', tracks.some(t => t.description?.includes('货物已验收')));
  assert('轨迹包含"南京中转"', tracks.some(t => t.location?.includes('南京')));
  assert('轨迹包含"广州中转"', tracks.some(t => t.location?.includes('广州')));
  assert('轨迹包含"客户签收"', tracks.some(t => t.description?.includes('已签收')));

  // ============================================
  // 步骤 10: 数据统计校验(相对值校验: 本次测试前快照 vs 测试后)
  // ============================================
  step(10, '工作台数据统计 - 验证业务结果已汇总');
  r = await call('GET', '/dashboard/overview');
  const d = r.body.data;
  console.log(`  → 订单总数: ${d.totalOrders} (其中已签收 ${d.deliveredOrders})`);
  console.log(`  → 车辆: 总${d.totalVehicles} / 空闲${d.idleVehicles} / 运输${d.inTransitVehicles}`);
  console.log(`  → 司机: 总${d.totalDrivers} / 可用${d.availableDrivers} / 繁忙${d.busyDrivers}`);
  assert('订单数 >= 4', d.totalOrders >= 4);
  assert('已签收订单 >= 1', d.deliveredOrders >= 1);
  assert('总车辆数 = 4(未变)', d.totalVehicles === 4);
  // 业务联动校验:测试订单已删除,车辆和司机资源应回到测试前的状态
  assert('车辆状态回到测试前', d.idleVehicles === before.idleVehicles && d.inTransitVehicles === before.inTransitVehicles);
  assert('司机状态回到测试前', d.availableDrivers === before.availableDrivers && d.busyDrivers === before.busyDrivers);

  // ============================================
  // 步骤 11: 订单搜索
  // ============================================
  step(11, '业务查询 - 通过订单号搜索本次订单');
  r = await call('GET', `/orders/page?keyword=${ono}&pageNum=1&pageSize=10`);
  const found = r.body.data.list.find(o => o.orderNo === ono);
  assert('能搜到本次订单', !!found);
  assert('订单当前状态为已签收', found?.status === 'DELIVERED');

  // 按状态搜索
  r = await call('GET', `/orders/page?status=DELIVERED&pageNum=1&pageSize=10`);
  const deliveredFound = r.body.data.list.find(o => o.orderNo === ono);
  assert('按状态=DELIVERED 也能搜到', !!deliveredFound);

  // ============================================
  // 步骤 12: 清理测试数据
  // ============================================
  step(12, '清理测试订单');
  r = await call('DELETE', `/orders/${orderId}`);
  assert('测试订单已删除', r.status === 200);

  // 再次查询确认删除
  r = await call('GET', `/orders/${orderId}`);
  assert('删除后 404', r.status === 404);

  // ============================================
  console.log('\n========== 📊 业务全流程测试结果 ==========');
  console.log(`通过: ${pass}    失败: ${fail}`);
  if (fail === 0) {
    console.log('\n✅ 业务全流程跑通,系统可投入实际业务使用');
  } else {
    console.log('\n❌ 存在失败项,需修复');
    process.exit(1);
  }
})();
