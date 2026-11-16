/*
 Navicat Premium Data Transfer

 Source Server         : tester
 Source Server Type    : MySQL
 Source Server Version : 100528 (10.5.28-MariaDB-log)
 Source Host           : localhost:3306
 Source Schema         : sikbc0126

 Target Server Type    : MySQL
 Target Server Version : 100528 (10.5.28-MariaDB-log)
 File Encoding         : 65001

 Date: 03/02/2026 09:48:41
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for mapping_radiologi_modality
-- ----------------------------
DROP TABLE IF EXISTS `mapping_radiologi_modality`;
CREATE TABLE `mapping_radiologi_modality`  (
  `kd_jenis_prw` varchar(150) CHARACTER SET latin1 COLLATE latin1_swedish_ci NOT NULL,
  `modality_code` varchar(10) CHARACTER SET latin1 COLLATE latin1_swedish_ci NOT NULL,
  INDEX `kd_jenis_prw`(`kd_jenis_prw` ASC) USING BTREE,
  CONSTRAINT `mapping_radiologi_modality_ibfk_1` FOREIGN KEY (`kd_jenis_prw`) REFERENCES `jns_perawatan_radiologi` (`kd_jenis_prw`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = latin1 COLLATE = latin1_swedish_ci ROW_FORMAT = Dynamic;

SET FOREIGN_KEY_CHECKS = 1;
