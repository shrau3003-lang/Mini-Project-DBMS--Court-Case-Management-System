-- MySQL dump 10.13  Distrib 8.0.46, for Win64 (x86_64)
--
-- Host: localhost    Database: dbms_miniproject
-- ------------------------------------------------------
-- Server version	8.0.46

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `cases`
--

DROP TABLE IF EXISTS `cases`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cases` (
  `CaseId` int NOT NULL,
  `CourtId` int DEFAULT NULL,
  `JudgeId` int DEFAULT NULL,
  `CaseTitle` varchar(100) NOT NULL,
  `CaseType` varchar(50) DEFAULT NULL,
  `CaseDis` varchar(50) DEFAULT NULL,
  `FilingDt` date DEFAULT NULL,
  `CaseStatus` varchar(50) DEFAULT NULL,
  PRIMARY KEY (`CaseId`),
  KEY `CourtId` (`CourtId`),
  KEY `JudgeId` (`JudgeId`),
  CONSTRAINT `cases_ibfk_1` FOREIGN KEY (`CourtId`) REFERENCES `court` (`CourtId`),
  CONSTRAINT `cases_ibfk_2` FOREIGN KEY (`JudgeId`) REFERENCES `judge` (`JudgeId`),
  CONSTRAINT `cases_chk_1` CHECK ((`CaseStatus` in (_utf8mb4'Pending',_utf8mb4'Completed')))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = cp850 */ ;
/*!50003 SET character_set_results = cp850 */ ;
/*!50003 SET collation_connection  = cp850_general_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`root`@`localhost`*/ /*!50003 TRIGGER `AfterCaseDelete` AFTER DELETE ON `cases` FOR EACH ROW BEGIN
    INSERT INTO Deleted_Cases
    (
        CaseId,
        CourtId,
        JudgeId,
        CaseTitle,
        CaseType,
        CaseDis,
        FilingDt,
        CaseStatus,
        DeletedAt
    )
    VALUES
    (
        OLD.CaseId,
        OLD.CourtId,
        OLD.JudgeId,
        OLD.CaseTitle,
        OLD.CaseType,
        OLD.CaseDis,
        OLD.FilingDt,
        OLD.CaseStatus,
        NOW()
    );
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Table structure for table `cases_client`
--

DROP TABLE IF EXISTS `cases_client`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cases_client` (
  `CaseId` int NOT NULL,
  `ClientId` int NOT NULL,
  PRIMARY KEY (`CaseId`,`ClientId`),
  KEY `ClientId` (`ClientId`),
  CONSTRAINT `cases_client_ibfk_1` FOREIGN KEY (`CaseId`) REFERENCES `cases` (`CaseId`) ON DELETE CASCADE,
  CONSTRAINT `cases_client_ibfk_2` FOREIGN KEY (`ClientId`) REFERENCES `client` (`ClientId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `cases_lawyer`
--

DROP TABLE IF EXISTS `cases_lawyer`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cases_lawyer` (
  `CaseId` int NOT NULL,
  `LawyerId` int NOT NULL,
  `StartingDt` date DEFAULT NULL,
  `EndDt` date DEFAULT NULL,
  PRIMARY KEY (`CaseId`,`LawyerId`),
  KEY `LawyerId` (`LawyerId`),
  CONSTRAINT `cases_lawyer_ibfk_1` FOREIGN KEY (`CaseId`) REFERENCES `cases` (`CaseId`) ON DELETE CASCADE,
  CONSTRAINT `cases_lawyer_ibfk_2` FOREIGN KEY (`LawyerId`) REFERENCES `lawyer` (`LawyerId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `client`
--

DROP TABLE IF EXISTS `client`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `client` (
  `ClientId` int NOT NULL,
  `ClientName` varchar(50) NOT NULL,
  `address` varchar(200) DEFAULT NULL,
  `Role` varchar(50) DEFAULT NULL,
  `ContNo` decimal(10,0) DEFAULT NULL,
  PRIMARY KEY (`ClientId`),
  UNIQUE KEY `ContNo` (`ContNo`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `court`
--

DROP TABLE IF EXISTS `court`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `court` (
  `CourtId` int NOT NULL,
  `CourtName` varchar(50) NOT NULL,
  `CourtType` varchar(50) DEFAULT NULL,
  `location` varchar(50) DEFAULT NULL,
  `ContNo` decimal(10,0) DEFAULT NULL,
  PRIMARY KEY (`CourtId`),
  UNIQUE KEY `ContNo` (`ContNo`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `deleted_cases`
--

DROP TABLE IF EXISTS `deleted_cases`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `deleted_cases` (
  `CaseId` int DEFAULT NULL,
  `CourtId` int DEFAULT NULL,
  `JudgeId` int DEFAULT NULL,
  `CaseTitle` varchar(100) DEFAULT NULL,
  `CaseType` varchar(50) DEFAULT NULL,
  `CaseDis` varchar(50) DEFAULT NULL,
  `FilingDt` date DEFAULT NULL,
  `CaseStatus` varchar(50) DEFAULT NULL,
  `DeletedAt` datetime DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `hearing`
--

DROP TABLE IF EXISTS `hearing`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `hearing` (
  `HearingId` int NOT NULL,
  `CaseId` int NOT NULL,
  `HearingTime` time DEFAULT NULL,
  `CourtRoom` varchar(10) DEFAULT NULL,
  `NextDt` date DEFAULT NULL,
  `HearingStatus` varchar(50) DEFAULT NULL,
  `proceeding` varchar(150) DEFAULT NULL,
  `HearingDt` date DEFAULT NULL,
  PRIMARY KEY (`HearingId`,`CaseId`),
  KEY `hearing_ibfk_1` (`CaseId`),
  CONSTRAINT `hearing_ibfk_1` FOREIGN KEY (`CaseId`) REFERENCES `cases` (`CaseId`) ON DELETE CASCADE,
  CONSTRAINT `HearingStatus_Check` CHECK ((`HearingStatus` in (_utf8mb4'Pending',_utf8mb4'Completed',_utf8mb4'Adjourned',_utf8mb4'Postponed')))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `judge`
--

DROP TABLE IF EXISTS `judge`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `judge` (
  `JudgeId` int NOT NULL,
  `CourtId` int DEFAULT NULL,
  `JudgeName` varchar(50) NOT NULL,
  `designation` varchar(50) DEFAULT NULL,
  `ContNo` decimal(10,0) DEFAULT NULL,
  `JoiningDt` date DEFAULT NULL,
  PRIMARY KEY (`JudgeId`),
  UNIQUE KEY `ContNo` (`ContNo`),
  KEY `CourtId` (`CourtId`),
  CONSTRAINT `judge_ibfk_1` FOREIGN KEY (`CourtId`) REFERENCES `court` (`CourtId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `judgement`
--

DROP TABLE IF EXISTS `judgement`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `judgement` (
  `JudgementId` int NOT NULL,
  `CaseId` int NOT NULL,
  `JudgementDt` date DEFAULT NULL,
  `Decision` varchar(100) NOT NULL,
  `JudgementSum` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`JudgementId`,`CaseId`),
  KEY `judgement_ibfk_1` (`CaseId`),
  CONSTRAINT `judgement_ibfk_1` FOREIGN KEY (`CaseId`) REFERENCES `cases` (`CaseId`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = cp850 */ ;
/*!50003 SET character_set_results = cp850 */ ;
/*!50003 SET collation_connection  = cp850_general_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`root`@`localhost`*/ /*!50003 TRIGGER `AfterJudgementInsert` AFTER INSERT ON `judgement` FOR EACH ROW BEGIN
    UPDATE Cases
    SET CaseStatus = 'Completed'
    WHERE CaseId = NEW.CaseId;
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Table structure for table `lawyer`
--

DROP TABLE IF EXISTS `lawyer`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `lawyer` (
  `LawyerId` int NOT NULL,
  `LawyerName` varchar(50) NOT NULL,
  `Role` varchar(50) DEFAULT NULL,
  `ContNo` decimal(10,0) DEFAULT NULL,
  PRIMARY KEY (`LawyerId`),
  UNIQUE KEY `ContNo` (`ContNo`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-11-29 21:30:49
