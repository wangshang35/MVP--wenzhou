export const WENZHOU_CENTER = [120.6508, 28.0189]

// 温州市各区县配置 - 使用高德DistrictSearch获取真实行政区划边界
// adcode为各区县行政区划代码，用于精确查询
export const districtBoundaries = [
  {
    name: '鹿城区',
    adcode: '330302',
    center: [120.65, 28.03],
    population: 1250000,
    depositAmount: 385.5,
    loanAmount: 298.3
  },
  {
    name: '瓯海区',
    adcode: '330304',
    center: [120.62, 27.98],
    population: 980000,
    depositAmount: 275.8,
    loanAmount: 215.2
  },
  {
    name: '龙湾区',
    adcode: '330303',
    center: [120.72, 27.96],
    population: 720000,
    depositAmount: 198.6,
    loanAmount: 165.4
  },
  {
    name: '瑞安市',
    adcode: '330381',
    center: [120.63, 27.82],
    population: 1450000,
    depositAmount: 325.4,
    loanAmount: 268.7
  },
  {
    name: '乐清市',
    adcode: '330382',
    center: [120.95, 28.10],
    population: 1380000,
    depositAmount: 358.2,
    loanAmount: 295.6
  },
  {
    name: '永嘉县',
    adcode: '330324',
    center: [120.65, 28.12],
    population: 860000,
    depositAmount: 185.3,
    loanAmount: 145.8
  },
  {
    name: '平阳县',
    adcode: '330326',
    center: [120.55, 27.62],
    population: 820000,
    depositAmount: 175.6,
    loanAmount: 138.2
  },
  {
    name: '苍南县',
    adcode: '330327',
    center: [120.48, 27.45],
    population: 920000,
    depositAmount: 195.8,
    loanAmount: 152.4
  },
  {
    name: '洞头区',
    adcode: '330305',
    center: [121.18, 27.85],
    population: 150000,
    depositAmount: 35.2,
    loanAmount: 28.6
  },
  {
    name: '文成县',
    adcode: '330328',
    center: [119.88, 27.88],
    population: 380000,
    depositAmount: 85.6,
    loanAmount: 62.8
  },
  {
    name: '泰顺县',
    adcode: '330329',
    center: [119.75, 27.62],
    population: 360000,
    depositAmount: 78.5,
    loanAmount: 58.2
  },
  {
    name: '龙港市',
    adcode: '330383',
    center: [120.52, 27.58],
    population: 430000,
    depositAmount: 95.8,
    loanAmount: 72.6
  }
]

export const bankBranches = [
  {
    id: 1,
    name: '温州银行总行',
    type: 'headquarter',
    address: '温州市鹿城区车站大道196号',
    phone: '0577-88998888',
    depositAmount: 350.5,
    loanAmount: 280.3,
    employeeCount: 268,
    lng: 120.6528,
    lat: 28.0169
  },
  {
    id: 2,
    name: '鹿城支行',
    type: 'branch',
    address: '温州市鹿城区人民东路128号',
    phone: '0577-88991001',
    depositAmount: 85.2,
    loanAmount: 68.5,
    employeeCount: 45,
    lng: 120.6458,
    lat: 28.0259
  },
  {
    id: 3,
    name: '瓯海支行',
    type: 'branch',
    address: '温州市瓯海区娄桥街道瓯海大道668号',
    phone: '0577-88991002',
    depositAmount: 72.8,
    loanAmount: 56.5,
    employeeCount: 38,
    lng: 120.6188,
    lat: 27.9859
  },
  {
    id: 4,
    name: '龙湾支行',
    type: 'branch',
    address: '温州市龙湾区永中街道永强大道888号',
    phone: '0577-88991003',
    depositAmount: 58.5,
    loanAmount: 46.2,
    employeeCount: 32,
    lng: 120.7188,
    lat: 27.9689
  },
  {
    id: 5,
    name: '瑞安支行',
    type: 'branch',
    address: '温州市瑞安市安阳街道万松东路188号',
    phone: '0577-88991004',
    depositAmount: 88.6,
    loanAmount: 72.3,
    employeeCount: 42,
    lng: 120.6288,
    lat: 27.8259
  },
  {
    id: 6,
    name: '乐清支行',
    type: 'branch',
    address: '温州市乐清市乐成街道宁康东路288号',
    phone: '0577-88991005',
    depositAmount: 95.2,
    loanAmount: 78.5,
    employeeCount: 48,
    lng: 120.9488,
    lat: 28.1059
  },
  {
    id: 7,
    name: '永嘉支行',
    type: 'branch',
    address: '温州市永嘉县瓯北街道阳光大道666号',
    phone: '0577-88991006',
    depositAmount: 48.5,
    loanAmount: 38.2,
    employeeCount: 28,
    lng: 120.6688,
    lat: 28.0859
  },
  {
    id: 8,
    name: '平阳支行',
    type: 'branch',
    address: '温州市平阳县昆阳镇人民路188号',
    phone: '0577-88991007',
    depositAmount: 42.8,
    loanAmount: 34.5,
    employeeCount: 26,
    lng: 120.5488,
    lat: 27.6259
  },
  {
    id: 9,
    name: '苍南支行',
    type: 'branch',
    address: '温州市苍南县灵溪镇玉苍路888号',
    phone: '0577-88991008',
    depositAmount: 48.5,
    loanAmount: 38.8,
    employeeCount: 30,
    lng: 120.4788,
    lat: 27.4559
  },
  {
    id: 10,
    name: '洞头支行',
    type: 'branch',
    address: '温州市洞头区北岙街道洞头大道288号',
    phone: '0577-88991009',
    depositAmount: 12.5,
    loanAmount: 9.8,
    employeeCount: 12,
    lng: 121.1788,
    lat: 27.8459
  },
  {
    id: 11,
    name: '文成支行',
    type: 'branch',
    address: '温州市文成县大峃镇建设路188号',
    phone: '0577-88991010',
    depositAmount: 25.5,
    loanAmount: 18.8,
    employeeCount: 18,
    lng: 119.8788,
    lat: 27.8759
  },
  {
    id: 12,
    name: '泰顺支行',
    type: 'branch',
    address: '温州市泰顺县罗阳镇东大街188号',
    phone: '0577-88991011',
    depositAmount: 22.8,
    loanAmount: 16.5,
    employeeCount: 16,
    lng: 119.7488,
    lat: 27.6159
  },
  {
    id: 13,
    name: '龙港支行',
    type: 'branch',
    address: '温州市龙港市龙港大道288号',
    phone: '0577-88991012',
    depositAmount: 28.5,
    loanAmount: 22.2,
    employeeCount: 20,
    lng: 120.5188,
    lat: 27.5759
  },
  {
    id: 14,
    name: '五马分理处',
    type: 'subbranch',
    address: '温州市鹿城区五马街128号',
    phone: '0577-88992001',
    depositAmount: 25.8,
    loanAmount: 19.5,
    employeeCount: 15,
    lng: 120.6428,
    lat: 28.0329
  },
  {
    id: 15,
    name: '江滨分理处',
    type: 'subbranch',
    address: '温州市鹿城区江滨西路288号',
    phone: '0577-88992002',
    depositAmount: 32.5,
    loanAmount: 24.8,
    employeeCount: 18,
    lng: 120.6628,
    lat: 28.0289
  },
  {
    id: 16,
    name: '新城分理处',
    type: 'subbranch',
    address: '温州市鹿城区新城大道188号',
    phone: '0577-88992003',
    depositAmount: 38.2,
    loanAmount: 29.5,
    employeeCount: 20,
    lng: 120.6688,
    lat: 28.0189
  },
  {
    id: 17,
    name: '茶山分理处',
    type: 'subbranch',
    address: '温州市瓯海区茶山街道温州大学城',
    phone: '0577-88992004',
    depositAmount: 18.5,
    loanAmount: 14.2,
    employeeCount: 12,
    lng: 120.6058,
    lat: 27.9559
  },
  {
    id: 18,
    name: '永中分理处',
    type: 'subbranch',
    address: '温州市龙湾区永中街道镇标路88号',
    phone: '0577-88992005',
    depositAmount: 22.8,
    loanAmount: 17.5,
    employeeCount: 14,
    lng: 120.7088,
    lat: 27.9759
  },
  {
    id: 19,
    name: '塘下分理处',
    type: 'subbranch',
    address: '温州市瑞安市塘下镇塘下大道288号',
    phone: '0577-88992006',
    depositAmount: 32.5,
    loanAmount: 25.8,
    employeeCount: 18,
    lng: 120.6988,
    lat: 27.8359
  },
  {
    id: 20,
    name: '柳市分理处',
    type: 'subbranch',
    address: '温州市乐清市柳市镇柳翁西路188号',
    phone: '0577-88992007',
    depositAmount: 45.8,
    loanAmount: 36.5,
    employeeCount: 22,
    lng: 120.8888,
    lat: 28.0359
  }
]

export const populationData = [
  { lng: 120.55, lat: 28.04, count: 125000, area: '鹿城-五马' },
  { lng: 120.65, lat: 28.02, count: 98000, area: '鹿城-新城' },
  { lng: 120.68, lat: 28.05, count: 85000, area: '鹿城-江滨' },
  { lng: 120.62, lat: 27.98, count: 72000, area: '瓯海-娄桥' },
  { lng: 120.60, lat: 27.95, count: 65000, area: '瓯海-茶山' },
  { lng: 120.72, lat: 27.96, count: 88000, area: '龙湾-永中' },
  { lng: 120.75, lat: 27.93, count: 75000, area: '龙湾-滨海' },
  { lng: 120.63, lat: 27.82, count: 95000, area: '瑞安-安阳' },
  { lng: 120.70, lat: 27.83, count: 68000, area: '瑞安-塘下' },
  { lng: 120.95, lat: 28.10, count: 88000, area: '乐清-乐成' },
  { lng: 120.89, lat: 28.04, count: 115000, area: '乐清-柳市' },
  { lng: 121.00, lat: 28.08, count: 72000, area: '乐清-盐盆' },
  { lng: 120.67, lat: 28.08, count: 55000, area: '永嘉-瓯北' },
  { lng: 120.65, lat: 28.15, count: 38000, area: '永嘉-上塘' },
  { lng: 120.55, lat: 27.62, count: 62000, area: '平阳-昆阳' },
  { lng: 120.57, lat: 27.60, count: 58000, area: '平阳-鳌江' },
  { lng: 120.48, lat: 27.45, count: 75000, area: '苍南-灵溪' },
  { lng: 120.52, lat: 27.58, count: 82000, area: '龙港-城区' },
  { lng: 121.18, lat: 27.85, count: 32000, area: '洞头-北岙' },
  { lng: 119.88, lat: 27.88, count: 45000, area: '文成-大峃' },
  { lng: 119.75, lat: 27.62, count: 42000, area: '泰顺-罗阳' }
]

export const bankStats = {
  totalDeposit: 1856.8,
  totalLoan: 1468.5,
  wealthManagement: 685.5,
  loanToDepositRatio: 79.1,
  totalAssets: 2856.8,
  depositGrowth: 8.5,
  loanGrowth: 12.3,
  profit: 38.5,
  customerCount: 285600
}

export const districtStats = districtBoundaries.map(d => ({
  name: d.name,
  population: d.population,
  depositAmount: d.depositAmount,
  loanAmount: d.loanAmount,
  depositRatio: ((d.depositAmount / bankStats.totalDeposit) * 100).toFixed(1),
  loanRatio: ((d.loanAmount / bankStats.totalLoan) * 100).toFixed(1)
}))