var REAL_ENTERPRISE_LOCATIONS = [
  { name: '温州华峰集团', lng: 120.632, lat: 27.808, region: '瑞安市', industry: '新材料', address: '温州市瑞安市经济开发区华峰路1号' },
  { name: '浙江正泰电器', lng: 120.833, lat: 28.032, region: '乐清市', industry: '电气设备', address: '温州市乐清市北白象镇正泰工业园区正泰路1号' },
  { name: '温州森马服饰', lng: 120.654, lat: 28.012, region: '瓯海区', industry: '商务服务', address: '温州市瓯海区娄桥街道森马大厦' },
  { name: '浙江报喜鸟服饰', lng: 120.648, lat: 28.005, region: '瓯海区', industry: '商务服务', address: '温州市瓯海区瓯海大道报喜鸟大厦' },
  { name: '温州人本集团', lng: 120.688, lat: 27.972, region: '龙湾区', industry: '机械制造', address: '温州市龙湾区温州经济技术开发区人本路' },
  { name: '华迪钢业集团', lng: 120.695, lat: 27.958, region: '龙湾区', industry: '制造业', address: '温州市龙湾区永中街道工业大道' },
  { name: '浙江天正集团', lng: 120.892, lat: 28.041, region: '乐清市', industry: '电气设备', address: '温州市乐清市柳市镇天正工业园' },
  { name: '温州德力西集团', lng: 120.887, lat: 28.038, region: '乐清市', industry: '电气设备', address: '温州市乐清市柳市镇德力西工业园' },
  { name: '人民电器集团', lng: 120.895, lat: 28.043, region: '乐清市', industry: '电气设备', address: '温州市乐清市柳市镇人民电器工业园' },
  { name: '长城电器集团', lng: 120.880, lat: 28.036, region: '乐清市', industry: '电气设备', address: '温州市乐清市柳市镇长城路' },
  { name: '温州奥康集团', lng: 120.578, lat: 28.036, region: '鹿城区', industry: '眼镜制造', address: '温州市鹿城区丰门街道中国鞋都奥康路' },
  { name: '浙江红蜻蜓鞋业', lng: 120.575, lat: 28.034, region: '鹿城区', industry: '眼镜制造', address: '温州市鹿城区丰门街道中国鞋都红蜻蜓路' },
  { name: '温州吉尔达鞋业', lng: 120.580, lat: 28.038, region: '鹿城区', industry: '眼镜制造', address: '温州市鹿城区丰门街道中国鞋都一期' },
  { name: '浙江康奈集团', lng: 120.572, lat: 28.035, region: '鹿城区', industry: '眼镜制造', address: '温州市鹿城区丰门街道中国鞋都三期' },
  { name: '温州东艺鞋业', lng: 120.576, lat: 28.032, region: '鹿城区', industry: '眼镜制造', address: '温州市鹿城区丰门街道腾飞路2号' },
  { name: '浙江蜘蛛王集团', lng: 120.582, lat: 28.040, region: '鹿城区', industry: '眼镜制造', address: '温州市鹿城区丰门街道鞋都大道' },
  { name: '温州法派服饰', lng: 120.780, lat: 27.932, region: '龙湾区', industry: '商务服务', address: '温州市龙湾区沙城街道滨海园区明珠路768号' },
  { name: '浙江乔顿服饰', lng: 120.645, lat: 28.008, region: '瓯海区', industry: '商务服务', address: '温州市瓯海区娄桥街道工业园乔顿路' },
  { name: '温州庄吉集团', lng: 120.650, lat: 28.015, region: '瓯海区', industry: '商务服务', address: '温州市瓯海区娄桥街道庄吉大厦' },
  { name: '浙江夏蒙服饰', lng: 120.640, lat: 28.003, region: '瓯海区', industry: '商务服务', address: '温州市瓯海区娄桥街道工业园' },
  { name: '温州立标科技', lng: 120.737, lat: 27.969, region: '龙湾区', industry: '信息技术', address: '温州市龙湾区蒲州街道疏南路25号' },
  { name: '浙江腾腾电气', lng: 120.890, lat: 28.040, region: '乐清市', industry: '电气设备', address: '温州市乐清市柳市镇腾飞路' },
  { name: '温州宏丰合金', lng: 120.698, lat: 27.965, region: '龙湾区', industry: '新材料', address: '温州市龙湾区温州经济技术开发区' },
  { name: '浙江福达合金', lng: 120.895, lat: 28.042, region: '乐清市', industry: '新材料', address: '温州市乐清市柳市镇福达路' },
  { name: '温州意华接插件', lng: 120.878, lat: 28.035, region: '乐清市', industry: '电气设备', address: '温州市乐清市柳市镇意华路' },
  { name: '浙江合兴集团', lng: 121.000, lat: 28.076, region: '乐清市', industry: '电气设备', address: '温州市乐清市盐盆街道乐清经济开发区' },
  { name: '温州合盛塑料', lng: 120.555, lat: 27.783, region: '瓯海区', industry: '塑料制品', address: '温州市瓯海区郭溪街道温瞿东路' },
  { name: '浙江华联机械', lng: 120.699, lat: 27.832, region: '瑞安市', industry: '机械制造', address: '温州市瑞安市塘下镇广场东路' },
  { name: '温州中化橡胶', lng: 120.696, lat: 27.960, region: '龙湾区', industry: '制造业', address: '温州市龙湾区温州工业园区' },
  { name: '浙江明泰标准件', lng: 120.885, lat: 28.039, region: '乐清市', industry: '机械制造', address: '温州市乐清市柳市镇明泰路' },
  { name: '温州强力紧固件', lng: 120.883, lat: 28.037, region: '乐清市', industry: '机械制造', address: '温州市乐清市柳市镇强力路' },
  { name: '浙江恒丰泰减速机制造', lng: 120.888, lat: 28.042, region: '乐清市', industry: '机械制造', address: '温州市乐清市柳市镇恒丰路' },
  { name: '温州通达光学', lng: 120.640, lat: 28.006, region: '瓯海区', industry: '眼镜制造', address: '温州市瓯海区娄桥街道景屿路' },
  { name: '浙江环球滤清器', lng: 120.699, lat: 27.830, region: '瑞安市', industry: '汽车制造', address: '温州市瑞安市塘下镇环球路' },
  { name: '温州华联机械', lng: 120.700, lat: 27.835, region: '瑞安市', industry: '机械制造', address: '温州市瑞安市塘下镇华联路' },
  { name: '浙江嘉利工业', lng: 120.620, lat: 27.980, region: '瓯海区', industry: '制造业', address: '温州市瓯海区仙岩街道凤康路1688号' },
  { name: '温州黎明液压', lng: 120.693, lat: 27.968, region: '龙湾区', industry: '机械制造', address: '温州市龙湾区温州经济技术开发区黎明路' },
  { name: '浙江石化阀门', lng: 120.761, lat: 27.834, region: '龙湾区', industry: '制造业', address: '温州市龙湾区海城街道塘永线' },
  { name: '温州挺宇集团', lng: 120.690, lat: 27.970, region: '龙湾区', industry: '制造业', address: '温州市龙湾区温州工业园区挺宇路' },
  { name: '浙江宣达实业', lng: 120.680, lat: 28.050, region: '永嘉县', industry: '制造业', address: '温州市永嘉县瓯北街道五星路宝龙阀门工业园' },
  { name: '温州中侨五金', lng: 120.685, lat: 27.965, region: '龙湾区', industry: '制造业', address: '温州市龙湾区温州工业园区中侨路' },
  { name: '浙江新德宝机械', lng: 120.892, lat: 28.041, region: '乐清市', industry: '机械制造', address: '温州市乐清市柳市镇新德宝路' },
  { name: '温州远东液压', lng: 120.692, lat: 27.962, region: '龙湾区', industry: '机械制造', address: '温州市龙湾区温州经济技术开发区远东路' },
  { name: '浙江永固金具', lng: 120.682, lat: 28.052, region: '永嘉县', industry: '电气设备', address: '温州市永嘉县瓯北街道永固路' },
  { name: '温州朝阳液压', lng: 120.688, lat: 27.960, region: '龙湾区', industry: '机械制造', address: '温州市龙湾区温州经济技术开发区朝阳路' },
  { name: '浙江中凯阀门', lng: 120.685, lat: 28.055, region: '永嘉县', industry: '制造业', address: '温州市永嘉县瓯北街道中凯路' },
  { name: '温州大众阀门', lng: 120.678, lat: 28.048, region: '永嘉县', industry: '制造业', address: '温州市永嘉县瓯北街道大众路' },
  { name: '浙江超达阀门', lng: 120.680, lat: 28.053, region: '永嘉县', industry: '制造业', address: '温州市永嘉县瓯北街道超达路' },
  { name: '温州保一阀门', lng: 120.675, lat: 28.050, region: '永嘉县', industry: '制造业', address: '温州市永嘉县瓯北街道保一路' },
  { name: '浙江伯特利阀门', lng: 120.682, lat: 28.056, region: '永嘉县', industry: '制造业', address: '温州市永嘉县瓯北街道伯特利路' },
  { name: '温州良精集团', lng: 120.688, lat: 28.058, region: '永嘉县', industry: '制造业', address: '温州市永嘉县瓯北街道良精路' },
  { name: '浙江凯喜姆阀门', lng: 120.676, lat: 28.052, region: '永嘉县', industry: '制造业', address: '温州市永嘉县瓯北街道凯喜姆路' },
  { name: '温州五洲阀门', lng: 120.679, lat: 28.054, region: '永嘉县', industry: '制造业', address: '温州市永嘉县瓯北街道五洲路' },
  { name: '浙江方圆阀门', lng: 120.673, lat: 28.049, region: '永嘉县', industry: '制造业', address: '温州市永嘉县瓯北街道方圆路' },
  { name: '温州海米特集团', lng: 120.695, lat: 27.955, region: '龙湾区', industry: '制造业', address: '温州市龙湾区温州工业园区海米特路' },
  { name: '浙江久运汽车零部件', lng: 120.699, lat: 27.833, region: '瑞安市', industry: '汽车制造', address: '温州市瑞安市塘下镇久运路' },
  { name: '温州华泰紧固件', lng: 120.886, lat: 28.038, region: '乐清市', industry: '机械制造', address: '温州市乐清市柳市镇华泰路' },
  { name: '浙江盛越电子科技', lng: 120.738, lat: 27.970, region: '龙湾区', industry: '信息技术', address: '温州市龙湾区蒲州街道盛越路' },
  { name: '温州宏源铜业', lng: 120.692, lat: 27.958, region: '龙湾区', industry: '制造业', address: '温州市龙湾区温州工业园区宏源路' },
  { name: '浙江三辰电器', lng: 120.890, lat: 28.044, region: '乐清市', industry: '电气设备', address: '温州市乐清市柳市镇三辰路' },
  { name: '温州金鑫五金', lng: 120.686, lat: 27.963, region: '龙湾区', industry: '制造业', address: '温州市龙湾区温州工业园区金鑫路' },
  { name: '浙江中星钢管', lng: 120.694, lat: 27.956, region: '龙湾区', industry: '制造业', address: '温州市龙湾区温州工业园区中星路' },
  { name: '温州利尔德电气', lng: 120.884, lat: 28.036, region: '乐清市', industry: '电气设备', address: '温州市乐清市柳市镇利尔德路' },
  { name: '浙江东亚医械', lng: 120.690, lat: 27.967, region: '龙湾区', industry: '医疗健康', address: '温州市龙湾区温州经济技术开发区东亚路' },
  { name: '温州华利医疗器械', lng: 120.693, lat: 27.964, region: '龙湾区', industry: '医疗健康', address: '温州市龙湾区温州经济技术开发区华利路' },
  { name: '浙江恒博电气制造', lng: 120.882, lat: 28.034, region: '乐清市', industry: '电气设备', address: '温州市乐清市柳市镇恒博路' },
  { name: '温州金桥铜业', lng: 120.687, lat: 27.961, region: '龙湾区', industry: '制造业', address: '温州市龙湾区温州工业园区金桥路' },
  { name: '温州精瑞工模', lng: 120.891, lat: 28.043, region: '乐清市', industry: '机械制造', address: '温州市乐清市柳市镇精瑞路' },
  { name: '温州南洋汽摩集团', lng: 120.635, lat: 27.800, region: '瑞安市', industry: '汽车制造', address: '温州市瑞安市塘下镇南洋路' },
  { name: '浙江星际实业', lng: 120.698, lat: 27.831, region: '瑞安市', industry: '汽车制造', address: '温州市瑞安市塘下镇星际路' },
  { name: '温州荣兴锻压', lng: 120.689, lat: 27.966, region: '龙湾区', industry: '制造业', address: '温州市龙湾区温州工业园区荣兴路' },
  { name: '温州中化塑料', lng: 120.555, lat: 27.785, region: '瓯海区', industry: '塑料制品', address: '温州市瓯海区郭溪街道中化路' },
  { name: '温州正大建材', lng: 120.643, lat: 28.010, region: '瓯海区', industry: '房地产', address: '温州市瓯海区娄桥街道正大路' },
  { name: '温州瓯斯达电器', lng: 120.642, lat: 28.007, region: '瓯海区', industry: '电气设备', address: '温州市瓯海区娄桥街道瓯斯达路' },
  { name: '浙江中立集团', lng: 120.638, lat: 28.004, region: '瓯海区', industry: '电气设备', address: '温州市瓯海区三溪工业园康宏西路1号' },
  { name: '温州宏达塑料', lng: 120.558, lat: 27.786, region: '瓯海区', industry: '塑料制品', address: '温州市瓯海区郭溪街道宏达路' },
  { name: '浙江华峰氨纶', lng: 120.633, lat: 27.806, region: '瑞安市', industry: '新材料', address: '温州市瑞安市经济开发区华峰氨纶路' },
  { name: '温州恒丰塑料', lng: 120.553, lat: 27.784, region: '瓯海区', industry: '塑料制品', address: '温州市瓯海区郭溪街道恒丰路' },
  { name: '浙江华峰合成树脂', lng: 120.634, lat: 27.809, region: '瑞安市', industry: '新材料', address: '温州市瑞安市经济开发区华峰树脂路' },
  { name: '温州金帝鞋业', lng: 120.780, lat: 27.930, region: '龙湾区', industry: '眼镜制造', address: '温州市龙湾区永兴街道滨海二道1288号' },
  { name: '浙江巨一集团', lng: 120.578, lat: 28.037, region: '鹿城区', industry: '眼镜制造', address: '温州市鹿城区丰门街道中国鞋都一期腾飞路2号' },
  { name: '温州泰马鞋业', lng: 120.577, lat: 28.033, region: '鹿城区', industry: '眼镜制造', address: '温州市鹿城区丰门街道中国鞋都泰马路' },
  { name: '浙江赛纳集团', lng: 120.581, lat: 28.039, region: '鹿城区', industry: '眼镜制造', address: '温州市鹿城区丰门街道中国鞋都赛纳路' },
  { name: '温州巨邦电气', lng: 120.889, lat: 28.040, region: '乐清市', industry: '电气设备', address: '温州市乐清市柳市镇巨邦路' },
  { name: '浙江麦田能源', lng: 120.782, lat: 27.928, region: '龙湾区', industry: '新能源', address: '温州市龙湾区永兴街道滨海园区麦田路' },
  { name: '温州科福龙阀门', lng: 120.681, lat: 28.051, region: '永嘉县', industry: '制造业', address: '温州市永嘉县瓯北街道科福龙路' },
  { name: '浙江致威电子', lng: 120.893, lat: 28.045, region: '乐清市', industry: '电气设备', address: '温州市乐清市柳市镇致威路' },
  { name: '温州金茂建设', lng: 120.652, lat: 28.018, region: '瓯海区', industry: '房地产', address: '温州市瓯海区娄桥街道金茂大厦' },
  { name: '浙江绿筑建筑', lng: 120.648, lat: 28.013, region: '瓯海区', industry: '房地产', address: '温州市瓯海区娄桥街道绿筑路' },
  { name: '温州新宇建设', lng: 120.655, lat: 28.020, region: '瓯海区', industry: '房地产', address: '温州市瓯海区娄桥街道新宇路' },
  { name: '浙江宏信建筑', lng: 120.650, lat: 28.016, region: '瓯海区', industry: '房地产', address: '温州市瓯海区娄桥街道宏信路' },
  { name: '德赛集团有限公司', lng: 120.625, lat: 27.975, region: '瓯海区', industry: '制造业', address: '温州市瓯海区仙岩工业园罗成路26号' },
  { name: '浙江亨达光学', lng: 120.641, lat: 28.009, region: '瓯海区', industry: '眼镜制造', address: '温州市瓯海区娄桥街道集光路518号' },
  { name: '浙江红润光学', lng: 120.639, lat: 28.005, region: '瓯海区', industry: '眼镜制造', address: '温州市瓯海区娄桥街道锦屿路17号' },
  { name: '温州八达光学', lng: 120.643, lat: 28.011, region: '瓯海区', industry: '眼镜制造', address: '温州市瓯海区娄桥工业园景屿路88号' },
  { name: '浙江假日休闲服饰', lng: 120.644, lat: 28.012, region: '瓯海区', industry: '商务服务', address: '温州市瓯海经济开发区娄桥工业园豪新路1号' },
  { name: '浙江万超电器', lng: 120.628, lat: 27.985, region: '瓯海区', industry: '电气设备', address: '温州市瓯海区瞿溪镇瓯海大道三溪路2号' },
  { name: '温州立华科技', lng: 120.646, lat: 28.014, region: '瓯海区', industry: '信息技术', address: '温州市瓯海区娄桥街道集贤路100号' },
  { name: '温州川洋电器', lng: 120.622, lat: 27.978, region: '瓯海区', industry: '电气设备', address: '温州市瓯海区仙岩工业园化成路12号' },
  { name: '浙江嘉利工业', lng: 120.620, lat: 27.976, region: '瓯海区', industry: '制造业', address: '温州市瓯海区仙岩街道凤康路1688号' },
  { name: '温州环球阀门', lng: 120.677, lat: 28.047, region: '永嘉县', industry: '制造业', address: '温州市永嘉县瓯北街道青峰路' },
  { name: '安德利集团', lng: 121.000, lat: 28.078, region: '乐清市', industry: '电气设备', address: '温州市乐清市乐清经济开发区纬七路208号' },
  { name: '良工阀门集团', lng: 120.780, lat: 27.935, region: '龙湾区', industry: '制造业', address: '温州市龙湾区永兴街道金海三道' },
  { name: '法派集团', lng: 120.778, lat: 27.933, region: '龙湾区', industry: '商务服务', address: '温州市龙湾区沙城街道滨海园区明珠路768号' },
  { name: '金帝集团', lng: 120.781, lat: 27.929, region: '龙湾区', industry: '眼镜制造', address: '温州市龙湾区永兴街道滨海二道1288号' },
  { name: '华威控股集团', lng: 120.775, lat: 27.940, region: '龙湾区', industry: '制造业', address: '温州市龙湾区天河街道滨海四道111号' },
  { name: '青山控股集团', lng: 120.695, lat: 27.955, region: '龙湾区', industry: '制造业', address: '温州市龙湾区温州工业园区青山路' },
  { name: '卓诗尼鞋业', lng: 120.783, lat: 27.931, region: '龙湾区', industry: '眼镜制造', address: '温州市龙湾区永兴街道卓诗尼路' },
  { name: '温州海螺集团', lng: 120.760, lat: 27.945, region: '龙湾区', industry: '制造业', address: '温州市龙湾区经济技术开发区雁荡东路318号' },
  { name: '温州强强集团', lng: 120.636, lat: 28.002, region: '瓯海区', industry: '制造业', address: '温州市瓯海区娄桥街道今汇路9号' },
  { name: '温州鸿升集团', lng: 120.762, lat: 27.835, region: '龙湾区', industry: '制造业', address: '温州市龙湾区海城街道琴棋山路' },
  { name: '教玩具产业基地', lng: 120.562, lat: 28.145, region: '永嘉县', industry: '制造业', address: '温州市永嘉县桥下镇新滨路垟湾工业区' },
  { name: '瑞安汽摩配基地', lng: 120.699, lat: 27.832, region: '瑞安市', industry: '汽车制造', address: '温州市瑞安市塘下镇广场东路89号' },
  { name: '龙湾制笔产业基地', lng: 120.737, lat: 27.969, region: '龙湾区', industry: '印刷包装', address: '温州市龙湾区蒲州街道疏南路25号' },
  { name: '乐清电气产业基地', lng: 121.000, lat: 28.076, region: '乐清市', industry: '电气设备', address: '温州市乐清市盐盆街道乐清经济开发区' },
  { name: '鹿城鞋类产业基地', lng: 120.578, lat: 28.036, region: '鹿城区', industry: '眼镜制造', address: '温州市鹿城区丰门街道中国鞋都三期' },
  { name: '苍南针织内衣基地', lng: 120.542, lat: 27.504, region: '苍南县', industry: '制造业', address: '温州市苍南县宜山镇人民路326号' },
  { name: '龙港礼品产业基地', lng: 120.523, lat: 27.581, region: '龙港市', industry: '贸易', address: '温州市龙港市龙港礼品城' },
  { name: '平阳鳌江企业', lng: 120.555, lat: 27.597, region: '平阳县', industry: '制造业', address: '温州市平阳县鳌江镇' },
  { name: '文成铜铃山企业', lng: 119.827, lat: 27.866, region: '文成县', industry: '旅游服务', address: '温州市文成县铜铃山镇' },
  { name: '泰顺生态企业', lng: 119.720, lat: 27.560, region: '泰顺县', industry: '农业', address: '温州市泰顺县罗阳镇' },
  { name: '洞头海洋企业', lng: 121.155, lat: 27.840, region: '洞头区', industry: '食品加工', address: '温州市洞头区洞头大道' },
  { name: '温州瓯飞集团', lng: 120.660, lat: 28.008, region: '鹿城区', industry: '投资管理', address: '温州市鹿城区南汇街道绣山路559号' }
]

var CONTACT_SURNAMES = ['张', '王', '李', '赵', '陈', '刘', '杨', '黄', '周', '吴', '徐', '孙', '马', '朱', '胡', '林', '郭', '何', '罗', '高']
var CONTACT_GIVEN_NAMES = ['伟', '芳', '娜', '敏', '静', '强', '磊', '洋', '艳', '勇', '军', '杰', '涛', '明', '超', '秀英', '丽', '桂英', '玲', '飞']
var POSITIONS = ['总经理', '董事长', '副总经理', '财务总监', '业务经理', '采购经理', '行政主管', '技术总监', '销售经理', '运营总监']

function randomPick(arr) {
  return arr[Math.floor(Math.random() * arr.length)]
}

function generatePhone() {
  var prefixes = ['138', '139', '136', '137', '135', '158', '159', '188', '187', '150', '151', '152', '153', '182', '183']
  return randomPick(prefixes) + String(Math.floor(Math.random() * 100000000)).padStart(8, '0')
}

function generateCustomerNo(index) {
  return 'CUS' + String(2026001 + index)
}

function generateContactName() {
  return randomPick(CONTACT_SURNAMES) + randomPick(CONTACT_GIVEN_NAMES)
}

function generateDate() {
  var year = 2025
  var month = Math.floor(Math.random() * 12) + 1
  var day = Math.floor(Math.random() * 28) + 1
  return year + '-' + String(month).padStart(2, '0') + '-' + String(day).padStart(2, '0')
}

function addSmallJitter(lng, lat) {
  var jitter = 0.003
  return {
    lng: Number((lng + (Math.random() - 0.5) * jitter).toFixed(6)),
    lat: Number((lat + (Math.random() - 0.5) * jitter).toFixed(6))
  }
}

export function generateNearbyCustomers(count) {
  var total = count || 60
  var customers = []
  var usedNames = new Set()

  for (var i = 0; i < total; i++) {
    var loc = REAL_ENTERPRISE_LOCATIONS[i % REAL_ENTERPRISE_LOCATIONS.length]
    var coord = addSmallJitter(loc.lng, loc.lat)
    var customerName = loc.name

    if (usedNames.has(customerName)) {
      var suffixes = ['有限公司', '股份有限公司', '集团有限公司', '科技有限公司', '实业有限公司']
      customerName = customerName + randomPick(suffixes)
    }
    usedNames.add(customerName)

    var customerType = Math.random() < 0.3 ? 'bank' : 'external'
    var statusOptions = ['potential', 'active', 'inactive']
    var statusWeights = [0.35, 0.5, 0.15]
    var rand = Math.random()
    var status = rand < statusWeights[0] ? statusOptions[0] : (rand < statusWeights[0] + statusWeights[1] ? statusOptions[1] : statusOptions[2])

    var intentionOptions = ['strong', 'cultivating', 'none', 'lost']
    var intentionWeights = [0.2, 0.35, 0.35, 0.1]
    var intRand = Math.random()
    var intention = intRand < intentionWeights[0] ? intentionOptions[0] : (intRand < intentionWeights[0] + intentionWeights[1] ? intentionOptions[1] : (intRand < intentionWeights[0] + intentionWeights[1] + intentionWeights[2] ? intentionOptions[2] : intentionOptions[3]))

    var createdAt = generateDate()

    customers.push({
      id: i + 1,
      customerNo: generateCustomerNo(i),
      customerName: customerName,
      customerType: customerType,
      industry: loc.industry,
      address: loc.address,
      longitude: coord.lng,
      latitude: coord.lat,
      contactName: generateContactName(),
      contactPhone: generatePhone(),
      contactPosition: randomPick(POSITIONS),
      managerId: customerType === 'bank' ? 'M' + String(Math.floor(Math.random() * 5) + 1).padStart(3, '0') : null,
      orgId: 'ORG' + String(Math.floor(Math.random() * 8) + 1).padStart(3, '0'),
      status: status,
      customerIntention: intention,
      region: loc.region,
      createdAt: createdAt,
      updatedAt: createdAt
    })
  }

  return customers
}

export var INDUSTRY_OPTIONS = [
  '制造业', '汽车制造', '电气设备', '机械制造', '塑料制品',
  '印刷包装', '食品加工', '农业', '旅游服务', '眼镜制造',
  '商务服务', '投资管理', '贸易', '新材料', '信息技术',
  '新能源', '医疗健康', '房地产'
].sort()

export var REGION_OPTIONS = [
  { value: '鹿城区', label: '鹿城区' },
  { value: '瓯海区', label: '瓯海区' },
  { value: '龙湾区', label: '龙湾区' },
  { value: '瑞安市', label: '瑞安市' },
  { value: '乐清市', label: '乐清市' },
  { value: '永嘉县', label: '永嘉县' },
  { value: '平阳县', label: '平阳县' },
  { value: '苍南县', label: '苍南县' },
  { value: '洞头区', label: '洞头区' },
  { value: '文成县', label: '文成县' },
  { value: '泰顺县', label: '泰顺县' },
  { value: '龙港市', label: '龙港市' }
]

export var STATUS_OPTIONS = [
  { value: 'potential', label: '潜在客户', tagType: 'warning' },
  { value: 'active', label: '活跃客户', tagType: 'success' },
  { value: 'inactive', label: '已停用', tagType: 'info' }
]

export var INTENTION_OPTIONS = [
  { value: 'strong', label: '意向强烈', color: '#E34D59' },
  { value: 'cultivating', label: '持续培育', color: '#4A7CF7' },
  { value: 'none', label: '暂无意向', color: '#9CA3AF' },
  { value: 'lost', label: '已流失', color: '#6B7280' }
]

export var WENZHOU_CENTER = [120.6508, 28.0189]
