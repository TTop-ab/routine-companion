-- 创建数据库
CREATE DATABASE IF NOT EXISTS routine_db DEFAULT CHARACTER SET utf8 COLLATE utf8_general_ci;

USE routine_db;

-- ----------------------------
-- Table structure for `user`
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
  `userId` varchar(30) NOT NULL,
  `userName` varchar(50) NOT NULL,
  `password` varchar(30) DEFAULT NULL,
  `deptId` varchar(30) DEFAULT NULL,
  `enrollDate` date DEFAULT NULL,
  `userType` char(1) NOT NULL,
  `remark` varchar(100) DEFAULT NULL,
  `telephone` varchar(30) DEFAULT NULL,
  `email` varchar(50) DEFAULT NULL,
  `address` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`userId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 ROW_FORMAT=COMPACT;

-- ----------------------------
-- Records of user (默认管理员账号)
-- ----------------------------
INSERT INTO `user` VALUES ('admin', '管理员', '123456', '001', '2026-01-01', '1', '系统管理员', '13800138000', 'admin@example.com', '北京市朝阳区');
INSERT INTO `user` VALUES ('user001', '测试用户', '123456', '002', '2026-01-15', '2', '普通用户', '13800138001', 'user@example.com', '北京市海淀区');

-- ----------------------------
-- Table structure for `task`
-- ----------------------------
DROP TABLE IF EXISTS `task`;
CREATE TABLE `task` (
  `taskId` bigint(11) NOT NULL AUTO_INCREMENT,
  `userId` varchar(30) NOT NULL,
  `taskName` varchar(50) NOT NULL,
  `taskType` char(4) NOT NULL DEFAULT '0103',
  `beginDate` date DEFAULT NULL,
  `endDate` date DEFAULT NULL,
  `createDate` date DEFAULT NULL,
  `priority` char(4) DEFAULT NULL,
  `taskState` char(4) NOT NULL DEFAULT '0201',
  `completedDate` date DEFAULT NULL,
  PRIMARY KEY (`taskId`)
) ENGINE=InnoDB AUTO_INCREMENT=88 DEFAULT CHARSET=utf8;

-- ----------------------------
-- Table structure for `workplan`
-- ----------------------------
DROP TABLE IF EXISTS `workplan`;
CREATE TABLE `workplan` (
  `planId` bigint(20) NOT NULL AUTO_INCREMENT,
  `userId` varchar(30) NOT NULL,
  `taskId` bigint(20) DEFAULT NULL COMMENT '所属任务',
  `content` varchar(50) NOT NULL,
  `beginTime` datetime NOT NULL,
  `endTime` datetime NOT NULL,
  `completionTime` datetime DEFAULT NULL,
  `spendHours` float(6,1) NOT NULL DEFAULT '0.0',
  `planState` char(4) DEFAULT '0301',
  PRIMARY KEY (`planId`)
) ENGINE=InnoDB AUTO_INCREMENT=175 DEFAULT CHARSET=utf8;

-- ----------------------------
-- Table structure for `dictionary`
-- ----------------------------
DROP TABLE IF EXISTS `dictionary`;
CREATE TABLE `dictionary` (
  `code` char(4) NOT NULL DEFAULT '',
  `name` varchar(30) DEFAULT NULL,
  `typeCode` char(2) DEFAULT NULL,
  PRIMARY KEY (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- ----------------------------
-- Records of dictionary
-- ----------------------------
INSERT INTO `dictionary` VALUES ('0101', '长期任务', '01');
INSERT INTO `dictionary` VALUES ('0102', '中期任务', '01');
INSERT INTO `dictionary` VALUES ('0103', '短期任务', '01');
INSERT INTO `dictionary` VALUES ('0201', '未开始', '02');
INSERT INTO `dictionary` VALUES ('0202', '进行中', '02');
INSERT INTO `dictionary` VALUES ('0203', '被阻塞', '02');
INSERT INTO `dictionary` VALUES ('0204', '已超期', '02');
INSERT INTO `dictionary` VALUES ('0205', '已完成', '02');
INSERT INTO `dictionary` VALUES ('0206', '已暂停', '02');
INSERT INTO `dictionary` VALUES ('0207', '已搁置', '02');
INSERT INTO `dictionary` VALUES ('0208', '已失效', '02');
INSERT INTO `dictionary` VALUES ('0301', '未完成', '03');
INSERT INTO `dictionary` VALUES ('0302', '较差', '03');
INSERT INTO `dictionary` VALUES ('0303', '一般', '03');
INSERT INTO `dictionary` VALUES ('0304', '较好', '03');
INSERT INTO `dictionary` VALUES ('0305', '好', '03');
INSERT INTO `dictionary` VALUES ('0401', '高', '04');
INSERT INTO `dictionary` VALUES ('0402', '中等', '04');
INSERT INTO `dictionary` VALUES ('0403', '低', '04');

-- ----------------------------
-- Table structure for `dictdatatype`
-- ----------------------------
DROP TABLE IF EXISTS `dictdatatype`;
CREATE TABLE `dictdatatype` (
  `typeCode` char(2) NOT NULL DEFAULT '',
  `typeName` varchar(30) DEFAULT NULL,
  PRIMARY KEY (`typeCode`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- ----------------------------
-- Records of dictdatatype
-- ----------------------------
INSERT INTO `dictdatatype` VALUES ('01', '任务类型');
INSERT INTO `dictdatatype` VALUES ('02', '任务状态');
INSERT INTO `dictdatatype` VALUES ('03', '计划状态');
INSERT INTO `dictdatatype` VALUES ('04', '优先级');
