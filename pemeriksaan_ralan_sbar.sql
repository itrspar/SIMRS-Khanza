/*
 Navicat Premium Data Transfer

 Source Server         : tester
 Source Server Type    : MySQL
 Source Server Version : 100528 (10.5.28-MariaDB-log)
 Source Host           : localhost:3306
 Source Schema         : sikgitfeb

 Target Server Type    : MySQL
 Target Server Version : 100528 (10.5.28-MariaDB-log)
 File Encoding         : 65001

 Date: 24/10/2026 14:01:30
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for pemeriksaan_ralan_sbar
-- ----------------------------
DROP TABLE IF EXISTS `pemeriksaan_ralan_sbar`;
CREATE TABLE `pemeriksaan_ralan_sbar`  (
  `no_rawat` varchar(17) CHARACTER SET latin1 COLLATE latin1_swedish_ci NOT NULL,
  `tgl_perawatan` date NOT NULL,
  `jam_rawat` time NOT NULL,
  `situation` varchar(2000) CHARACTER SET latin1 COLLATE latin1_swedish_ci NULL DEFAULT NULL,
  `background` varchar(2000) CHARACTER SET latin1 COLLATE latin1_swedish_ci NULL DEFAULT NULL,
  `assesment` varchar(2000) CHARACTER SET latin1 COLLATE latin1_swedish_ci NOT NULL,
  `recommendation` varchar(2000) CHARACTER SET latin1 COLLATE latin1_swedish_ci NOT NULL,
  `nip` varchar(20) CHARACTER SET latin1 COLLATE latin1_swedish_ci NOT NULL,
  `tulis` varchar(2000) CHARACTER SET latin1 COLLATE latin1_swedish_ci NOT NULL,
  `baca` enum('Belum','Sudah') CHARACTER SET latin1 COLLATE latin1_swedish_ci NOT NULL,
  `konfirmasi` enum('Belum','Sudah') CHARACTER SET latin1 COLLATE latin1_swedish_ci NOT NULL,
  `kd_dokter` varchar(20) CHARACTER SET latin1 COLLATE latin1_swedish_ci NOT NULL,
  PRIMARY KEY (`no_rawat`, `tgl_perawatan`, `jam_rawat`) USING BTREE,
  INDEX `no_rawat`(`no_rawat` ASC) USING BTREE,
  INDEX `nip`(`nip` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = latin1 COLLATE = latin1_swedish_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for validasi_pemeriksaan_sbar_ralan
-- ----------------------------
DROP TABLE IF EXISTS `validasi_pemeriksaan_sbar_ralan`;
CREATE TABLE `validasi_pemeriksaan_sbar_ralan`  (
  `no_rawat` varchar(17) CHARACTER SET latin1 COLLATE latin1_swedish_ci NOT NULL,
  `tgl_perawatan` date NOT NULL,
  `jam_rawat` time NOT NULL,
  `situation` text CHARACTER SET latin1 COLLATE latin1_swedish_ci NOT NULL,
  `background` text CHARACTER SET latin1 COLLATE latin1_swedish_ci NOT NULL,
  `assesment` text CHARACTER SET latin1 COLLATE latin1_swedish_ci NOT NULL,
  `recommendation` text CHARACTER SET latin1 COLLATE latin1_swedish_ci NOT NULL,
  `nik` varchar(20) CHARACTER SET latin1 COLLATE latin1_swedish_ci NOT NULL,
  `nik_validator` varchar(20) CHARACTER SET latin1 COLLATE latin1_swedish_ci NOT NULL,
  `tgl_validasi` date NOT NULL,
  `jam_validasi` time NOT NULL,
  `status_validasi` enum('-','Validasi','Tidak Di Validasi') CHARACTER SET latin1 COLLATE latin1_swedish_ci NOT NULL,
  PRIMARY KEY (`no_rawat`, `tgl_perawatan`, `jam_rawat`) USING BTREE,
  INDEX `no_rawat`(`no_rawat` ASC) USING BTREE,
  INDEX `validasi_pemeriksaan_sbar_2`(`nik` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = latin1 COLLATE = latin1_swedish_ci ROW_FORMAT = DYNAMIC;

SET FOREIGN_KEY_CHECKS = 1;
