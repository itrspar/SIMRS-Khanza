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

 Date: 02/10/2026 11:20:29
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for skoring_vbac_flamm_geiger
-- ----------------------------
DROP TABLE IF EXISTS `skoring_vbac_flamm_geiger`;
CREATE TABLE `skoring_vbac_flamm_geiger`  (
  `no_rawat` varchar(17) CHARACTER SET latin1 COLLATE latin1_swedish_ci NOT NULL,
  `tanggal` datetime NOT NULL,
  `kd_dokter` varchar(20) CHARACTER SET latin1 COLLATE latin1_swedish_ci NOT NULL,
  `usia_kurang_40` enum('Ya','Tidak') CHARACTER SET latin1 COLLATE latin1_swedish_ci NOT NULL,
  `riwayat_pervaginam` enum('Sebelum & Sesudah SC','Sesudah SC Pertama','Sebelum SC Pertama','Tidak Pernah') CHARACTER SET latin1 COLLATE latin1_swedish_ci NOT NULL,
  `alasan_sc_bukan_cpd` enum('Ya','Tidak') CHARACTER SET latin1 COLLATE latin1_swedish_ci NOT NULL,
  `pendataran_serviks` enum('>75%','25-75%','<25%') CHARACTER SET latin1 COLLATE latin1_swedish_ci NOT NULL,
  `dilatasi_4cm` enum('Ya','Tidak') CHARACTER SET latin1 COLLATE latin1_swedish_ci NOT NULL,
  `total_skor` tinyint NOT NULL,
  `perkiraan_keberhasilan` varchar(20) CHARACTER SET latin1 COLLATE latin1_swedish_ci NOT NULL,
  `evaluasi` enum('-','Baik','Tidak Baik') CHARACTER SET latin1 COLLATE latin1_swedish_ci NOT NULL DEFAULT '-',
  `catatan` varchar(200) CHARACTER SET latin1 COLLATE latin1_swedish_ci NULL DEFAULT NULL,
  PRIMARY KEY (`no_rawat`) USING BTREE,
  INDEX `kd_dokter`(`kd_dokter` ASC) USING BTREE,
  CONSTRAINT `skoring_vbac_flamm_geiger_ibfk_1` FOREIGN KEY (`no_rawat`) REFERENCES `reg_periksa` (`no_rawat`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `skoring_vbac_flamm_geiger_ibfk_2` FOREIGN KEY (`kd_dokter`) REFERENCES `dokter` (`kd_dokter`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = latin1 COLLATE = latin1_swedish_ci ROW_FORMAT = DYNAMIC;

SET FOREIGN_KEY_CHECKS = 1;
