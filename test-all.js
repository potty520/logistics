// 全功能 API 测试脚本
const http = require('http');

const BASE = 'http://127.0.0.1:8000/api';
let token = '';
let pass = 0, fail = 0;
const failures = [];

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

function assert(name, cond, extra = '') {
  if (cond) { pass++; console.log('  ✓ ' + name); }
  else { fail++; failures.push(name + (extra ? ' - ' + extra : '')); console.log('  ✗ ' + name + (extra ? '  (' + extra + ')' : '')); }
}

async function sleep(ms) { return new Promise(r => setTimeout(r, ms)); }

(async () => {
  console.log('\n========== 1. 认证模块 ==========');
  // 1.1 错误密码
  let r = await call('POST', '/auth/login', { username: 'admin', password: 'wrong' }, false);
  assert('错误密码应返回 401', r.status === 401, 'got ' + r.status);
  // 1.2 正确登录
  r = await call('POST', '/auth/login', { username: 'admin', password: '123456' }, false);
  assert('正确登录返回 200', r.status === 200, 'got ' + r.status);
  assert('返回 token', !!r.body.data?.token);
  assert('返回角色为 ADMIN', r.body.data?.role === 'ADMIN');
  token = r.body.data?.token;
  // 1.3 当前用户
  r = await call('GET', '/auth/me');
  assert('me 返回 200', r.status === 200);
  assert('me 返回 username', r.body.data?.username === 'admin');
  // 1.4 未授权访问
  r = await call('GET', '/auth/me', null, false);
  assert('未授权访问返回 401', r.status === 401);

  console.log('\n========== 2. 工作台 ==========');
  r = await call('GET', '/dashboard/overview');
  assert('overview 返回 200', r.status === 200);
  assert('totalOrders 存在', typeof r.body.data?.totalOrders === 'number');
  assert('recentOrders 是数组', Array.isArray(r.body.data?.recentOrders));
  assert('statusDistribution 是数组', Array.isArray(r.body.data?.statusDistribution));
  console.log('  → 订单:' + r.body.data.totalOrders + ' 车:' + r.body.data.totalVehicles + ' 司机:' + r.body.data.totalDrivers + ' 仓:' + r.body.data.totalWarehouses);

  console.log('\n========== 3. 仓库 CRUD ==========');
  // 3.1 分页
  r = await call('GET', '/warehouses/page?pageNum=1&pageSize=5');
  assert('仓库分页 200', r.status === 200);
  assert('返回 list', Array.isArray(r.body.data?.list));
  const oldWarehouseCount = r.body.data?.total || 0;
  // 3.2 全部
  r = await call('GET', '/warehouses/all');
  assert('仓库全部 200', r.status === 200);
  assert('全部是数组', Array.isArray(r.body.data));
  // 3.3 创建
  const wNo = 'WH' + Date.now();
  r = await call('POST', '/warehouses', { code: wNo, name: '测试仓库', address: '测试地址', manager: '测试人', phone: '13800000000', capacity: 500, used: 100, status: 'ACTIVE' });
  assert('创建仓库 200', r.status === 200, r.body.message);
  const wid = r.body.data?.id;
  // 3.4 重名校验
  r = await call('POST', '/warehouses', { code: wNo, name: '重复', capacity: 0, used: 0 });
  assert('重复编码应失败', r.status !== 200, r.body.message);
  // 3.5 编辑
  r = await call('PUT', '/warehouses/' + wid, { code: wNo, name: '测试仓库-改名', address: '新地址', manager: 'm', phone: '1', capacity: 600, used: 50, status: 'ACTIVE' });
  assert('编辑仓库 200', r.status === 200);
  assert('名称已更新', r.body.data?.name === '测试仓库-改名');
  // 3.6 详情
  r = await call('GET', '/warehouses/' + wid);
  assert('仓库详情 200', r.status === 200);
  // 3.7 删除
  r = await call('DELETE', '/warehouses/' + wid);
  assert('删除仓库 200', r.status === 200);
  r = await call('GET', '/warehouses/' + wid);
  assert('删除后查不到', r.status === 404);

  console.log('\n========== 4. 司机 CRUD ==========');
  r = await call('GET', '/drivers/page?pageNum=1&pageSize=5');
  assert('司机分页 200', r.status === 200);
  const oldDriverCount = r.body.data?.total || 0;
  r = await call('GET', '/drivers/all');
  assert('司机全部 200', r.status === 200);
  // 创建
  r = await call('POST', '/drivers', { name: '测试司机', phone: '13900000000', idCard: '110101199001010000', licenseNo: 'TEST' + Date.now(), licenseType: 'B2', status: 'AVAILABLE' });
  assert('创建司机 200', r.status === 200, r.body.message);
  const did = r.body.data?.id;
  // 编辑
  r = await call('PUT', '/drivers/' + did, { name: '测试司机-改名', phone: '139', idCard: '1', licenseNo: 'T', licenseType: 'A1', status: 'BUSY' });
  assert('编辑司机 200', r.status === 200);
  assert('状态已更新', r.body.data?.status === 'BUSY');
  // 详情
  r = await call('GET', '/drivers/' + did);
  assert('司机详情 200', r.status === 200);
  // 删除
  r = await call('DELETE', '/drivers/' + did);
  assert('删除司机 200', r.status === 200);

  console.log('\n========== 5. 车辆 CRUD ==========');
  r = await call('GET', '/vehicles/page?pageNum=1&pageSize=5');
  assert('车辆分页 200', r.status === 200);
  r = await call('GET', '/vehicles/all');
  assert('车辆全部 200', r.status === 200);
  // 创建
  const plateNo = 'TEST' + Date.now();
  r = await call('POST', '/vehicles', { plateNo, type: '厢式货车', loadCapacity: 5, volume: 20, driverId: null, status: 'IDLE' });
  assert('创建车辆 200', r.status === 200, r.body.message);
  const vid = r.body.data?.id;
  // 重车牌
  r = await call('POST', '/vehicles', { plateNo, type: '厢式货车', loadCapacity: 1, volume: 1, status: 'IDLE' });
  assert('重车牌应失败', r.status !== 200, r.body.message);
  // 编辑
  r = await call('PUT', '/vehicles/' + vid, { plateNo, type: '冷藏车', loadCapacity: 8, volume: 25, driverId: null, status: 'MAINTENANCE' });
  assert('编辑车辆 200', r.status === 200);
  assert('类型已更新', r.body.data?.type === '冷藏车');
  // 删除
  r = await call('DELETE', '/vehicles/' + vid);
  assert('删除车辆 200', r.status === 200);

  console.log('\n========== 6. 订单 CRUD + 状态流转 + 轨迹 ==========');
  r = await call('GET', '/orders/page?pageNum=1&pageSize=5');
  assert('订单分页 200', r.status === 200);
  assert('返回 list', Array.isArray(r.body.data?.list));
  // 关键字搜索
  r = await call('GET', '/orders/page?keyword=LG&pageNum=1&pageSize=5');
  assert('关键字搜索 200', r.status === 200);
  // 状态筛选
  r = await call('GET', '/orders/page?status=PENDING&pageNum=1&pageSize=5');
  assert('状态筛选 200', r.status === 200);
  // 创建订单
  const ono = 'TEST' + Date.now();
  r = await call('POST', '/orders', {
    orderNo: ono, senderName: '测试发货', senderPhone: '138', senderAddress: 'A地',
    receiverName: '测试收货', receiverPhone: '139', receiverAddress: 'B地',
    goodsName: '测试货物', goodsWeight: 10, goodsVolume: 1, quantity: 1, freight: 100,
    warehouseId: null, vehicleId: null, driverId: null, remark: 'remark'
  });
  assert('创建订单 200', r.status === 200, r.body.message);
  const oid = r.body.data?.id;
  assert('初始状态为 PENDING', r.body.data?.status === 'PENDING');
  // 重复订单号
  r = await call('POST', '/orders', { orderNo: ono, senderName: 'a', receiverName: 'b' });
  assert('重复订单号应失败', r.status !== 200, r.body.message);
  // 编辑
  r = await call('PUT', '/orders/' + oid, {
    orderNo: ono, senderName: '测试发货-改', senderPhone: '138', senderAddress: 'A',
    receiverName: '测试收货', receiverPhone: '139', receiverAddress: 'B',
    goodsName: 'g', goodsWeight: 5, goodsVolume: 1, quantity: 2, freight: 200
  });
  assert('编辑订单 200', r.status === 200);
  assert('发货人已更新', r.body.data?.senderName === '测试发货-改');
  // 状态流转: PENDING -> PICKED_UP
  r = await call('PATCH', '/orders/' + oid + '/status', { status: 'PICKED_UP', location: '上海仓库', description: '已揽件', operator: '测试员' });
  assert('状态: PENDING->PICKED_UP 200', r.status === 200);
  assert('状态已变更', r.body.data?.status === 'PICKED_UP');
  // PICKED_UP -> IN_TRANSIT
  r = await call('PATCH', '/orders/' + oid + '/status', { status: 'IN_TRANSIT', location: '高速公路', description: '运输途中' });
  assert('状态: ->IN_TRANSIT 200', r.status === 200);
  // IN_TRANSIT -> DELIVERED
  r = await call('PATCH', '/orders/' + oid + '/status', { status: 'DELIVERED', location: '目的地', description: '客户签收' });
  assert('状态: ->DELIVERED 200', r.status === 200);
  // 物流轨迹(应有 4 条: 创建 + 3 次状态更新)
  r = await call('GET', '/orders/' + oid + '/tracking');
  assert('轨迹 200', r.status === 200);
  assert('轨迹至少 4 条', r.body.data?.length >= 4, 'actual ' + r.body.data?.length);
  console.log('  → 轨迹条数: ' + r.body.data?.length);
  // 详情
  r = await call('GET', '/orders/' + oid);
  assert('订单详情 200', r.status === 200);
  // 删除
  r = await call('DELETE', '/orders/' + oid);
  assert('删除订单 200', r.status === 200);

  console.log('\n========== 7. 边界与校验 ==========');
  // 7.1 登录空参数
  r = await call('POST', '/auth/login', { username: '', password: '' }, false);
  assert('空用户名应 400', r.status === 400, 'got ' + r.status);
  // 7.2 不存在的 ID
  r = await call('GET', '/orders/999999');
  assert('不存在订单 404', r.status === 404);
  r = await call('GET', '/warehouses/999999');
  assert('不存在仓库 404', r.status === 404);
  // 7.3 删除不存在的
  r = await call('DELETE', '/drivers/999999');
  assert('删除不存在司机 500/异常', r.status >= 400);

  console.log('\n========== 8. 最终统计 ==========');
  r = await call('GET', '/dashboard/overview');
  console.log('  → 当前订单:' + r.body.data.totalOrders + ' 待处理:' + r.body.data.pendingOrders + ' 运输中:' + r.body.data.inTransitOrders + ' 已签收:' + r.body.data.deliveredOrders);
  console.log('  → 仓库:' + r.body.data.totalWarehouses + ' 车辆:' + r.body.data.totalVehicles + ' 司机:' + r.body.data.totalDrivers);

  console.log('\n========== 测试结果 ==========');
  console.log('通过: ' + pass);
  console.log('失败: ' + fail);
  if (failures.length) {
    console.log('\n失败项:');
    failures.forEach(f => console.log('  - ' + f));
    process.exit(1);
  } else {
    console.log('\n✅ 全部通过');
  }
})();
