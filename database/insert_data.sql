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
-- Dumping data for table `cases`
--

LOCK TABLES `cases` WRITE;
/*!40000 ALTER TABLE `cases` DISABLE KEYS */;
INSERT INTO `cases` VALUES (101,1,1,'State vs Rahul Sharma','Criminal','Theft','2022-08-10','Completed'),(102,4,4,'Asha Patil vs Neha Patil','Civil','Property Dispute','2025-02-15','Completed'),(103,2,3,'Ramesh Enterprises vs TechNova','Commercial','Contract Breach','2022-05-20','Completed'),(104,5,5,'Pooja Verma vs Amit Verma','Civil','Property Dispute','2025-07-12','Pending'),(105,8,8,'State vs Imran Khan','Criminal','Fraud','2021-11-15','Completed'),(106,6,6,'Pooja Verma vs Amit Verma','Family','Divorce','2026-01-01','Pending'),(107,10,7,'Snehal Rao vs Mohan Rao','Consumer','Defective Product','2022-06-10','Completed'),(108,4,4,'Mehta Industries vs State','Civil','Land Dispute','2026-01-20','Pending'),(109,9,9,'State vs CyberTech Solutions','Cyber','Unauthorized Data Access','2023-09-15','Completed'),(110,4,4,'TEST - JDBC GUI','Civil','UI Integration Test','2026-10-12','Pending');
/*!40000 ALTER TABLE `cases` ENABLE KEYS */;
UNLOCK TABLES;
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
-- Dumping data for table `cases_client`
--

LOCK TABLES `cases_client` WRITE;
/*!40000 ALTER TABLE `cases_client` DISABLE KEYS */;
INSERT INTO `cases_client` VALUES (101,1),(101,2),(102,2),(103,3),(104,4),(106,4),(104,5),(108,6),(107,7),(105,8),(109,9);
/*!40000 ALTER TABLE `cases_client` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `cases_lawyer`
--

LOCK TABLES `cases_lawyer` WRITE;
/*!40000 ALTER TABLE `cases_lawyer` DISABLE KEYS */;
INSERT INTO `cases_lawyer` VALUES (101,1,'2022-08-21','2023-05-15'),(101,5,'2022-08-20','2023-05-15'),(102,6,'2025-02-20',NULL),(103,3,'2022-06-01','2023-04-15'),(104,10,'2025-07-20',NULL),(105,5,'2021-11-20','2022-07-20'),(106,4,'2025-03-25',NULL),(107,7,'2022-06-20','2023-03-10'),(108,6,'2026-01-25',NULL),(109,9,'2023-09-25','2024-06-10');
/*!40000 ALTER TABLE `cases_lawyer` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `client`
--

LOCK TABLES `client` WRITE;
/*!40000 ALTER TABLE `client` DISABLE KEYS */;
INSERT INTO `client` VALUES (1,'Rahul Sharma','Pune, Maharashtra','Defendant',9820000001),(2,'Asha Patil','Pune, Maharashtra','Plaintiff',9820000099),(3,'Ramesh Enterprises','Nashik, Maharashtra','Plaintiff',9820000003),(4,'Pooja Verma','Pune, Maharashtra','Petitioner',9820000004),(5,'Amit Verma','Thane, Maharashtra','Respondent',9820000005),(6,'Mehta Industries','Pune, Maharashtra','Plaintiff',9820000006),(7,'Snehal Rao','Pune, Maharashtra','Petitioner',9820000007),(8,'Imran Khan','Pune, Maharashtra','Defendant',9820000008),(9,'CyberTech Solutions','Nagpur, Maharashtra','Defendant',9820000009),(10,'Snehal Traders','Pune, Maharashtra','Complainant',9820000010);
/*!40000 ALTER TABLE `client` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `court`
--

LOCK TABLES `court` WRITE;
/*!40000 ALTER TABLE `court` DISABLE KEYS */;
INSERT INTO `court` VALUES (1,'Pune District Court','District','Pune',2025510001),(2,'Nashik District Court','District','Nashik',2532510002),(3,'Mumbai District Court','District','Mumbai',2225510003),(4,'Pune Civil Court','Civil','Pune',2025510004),(5,'Thane Civil Court','Civil','Thane',2225510005),(6,'Pune Family Court','Family','Pune',2025510006),(7,'Mumbai Family Court','Family','Mumbai',2225510007),(8,'Pune Sessions Court','Sessions','Pune',2025510008),(9,'Nagpur Sessions Court','Sessions','Nagpur',7122510009),(10,'Pune Consumer Court','Consumer','Pune',2025510010);
/*!40000 ALTER TABLE `court` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `deleted_cases`
--

LOCK TABLES `deleted_cases` WRITE;
/*!40000 ALTER TABLE `deleted_cases` DISABLE KEYS */;
INSERT INTO `deleted_cases` VALUES (110,10,10,'Snehal Traders vs XYZ Ltd','Consumer','Defective Product','2026-03-05','Pending','2026-10-07 14:59:08'),(111,3,10,'testing','Commercial','ui test','2026-10-19','Pending','2026-10-19 13:53:16'),(111,NULL,NULL,'Test Purpose','Cyber','For Testing','2026-10-19','Pending','2026-10-19 16:33:00');
/*!40000 ALTER TABLE `deleted_cases` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `hearing`
--

LOCK TABLES `hearing` WRITE;
/*!40000 ALTER TABLE `hearing` DISABLE KEYS */;
INSERT INTO `hearing` VALUES (1,101,'10:30:00','CR-101','2023-04-05','Completed','Evidence Recording','2023-02-15'),(1,102,'10:00:00','CR-102','2026-10-20','Completed','Property Evidence','2026-09-15'),(1,103,'12:00:00','CR-201','2023-04-10','Completed','Document Verification','2023-02-15'),(1,104,'11:30:00','CR-401','2026-10-25','Completed','Property Evidence','2026-09-20'),(1,105,'02:00:00','CR-501','2022-07-15','Completed','Cross Examination','2022-05-15'),(1,106,'09:30:00','CR-601','2026-10-25','Completed','Counselling','2026-09-10'),(1,107,'03:00:00','CR-701','2023-03-01','Completed','Consumer Evidence','2023-01-20'),(1,108,'10:15:00','CR-401','2026-10-30','Completed','Land Record Verification','2026-08-25'),(1,109,'01:30:00','CR-901','2024-05-10','Completed','Digital Evidence Review','2024-04-18'),(2,101,'11:00:00','CR-101','2023-05-10','Postponed','Final Arguments','2023-04-05'),(2,102,'11:00:00','CR-102','2026-11-10','Pending','Witness Examination','2026-10-20'),(2,103,'01:00:00','CR-201',NULL,'Completed','Final Arguments and Decision','2023-04-10'),(2,104,'11:30:00','CR-401','2026-11-05','Adjourned','Witness Examination','2026-10-25'),(2,105,'02:30:00','CR-501',NULL,'Completed','Final Arguments and Decision','2022-07-15'),(2,106,'10:00:00','CR-601','2026-11-15','Postponed','Family Mediation','2026-10-25'),(2,107,'03:30:00','CR-701',NULL,'Completed','Final Arguments and Decision','2023-03-01'),(2,108,'10:30:00','CR-401','2026-11-20','Pending','Land Evidence','2026-10-30'),(2,109,'02:00:00','CR-901',NULL,'Completed','Final Decision','2024-05-10'),(3,101,'10:00:00','CR-101',NULL,'Completed','Final Arguments and Decision','2023-05-10'),(22,101,'11:00:00','C-4','2026-11-15','Pending','Case hearing scheduled','2026-10-20');
/*!40000 ALTER TABLE `hearing` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `judge`
--

LOCK TABLES `judge` WRITE;
/*!40000 ALTER TABLE `judge` DISABLE KEYS */;
INSERT INTO `judge` VALUES (1,1,'Anil Deshmukh','District Judge',9876500001,'2018-06-15'),(2,1,'Meera Kulkarni','Additional District Judge',9876500002,'2020-01-10'),(3,2,'Rajesh Patil','District Judge',9876500003,'2017-09-20'),(4,4,'Sneha Joshi','Civil Judge',9876500004,'2021-03-12'),(5,5,'Vikas Shinde','Senior Civil Judge',9876500005,'2019-08-18'),(6,6,'Priya More','Family Court Judge',9876500006,'2020-07-25'),(7,10,'Amit Bhosale','Consumer Forum Judge',9876500007,'2021-10-08'),(8,8,'Rohan Chavan','Sessions Judge',9876500008,'2016-11-05'),(9,9,'Neha Jadhav','Cyber Crime Judge',9876500009,'2019-01-16'),(10,10,'Kavita Shah','Consumer Forum Judge',9876500010,'2022-02-14');
/*!40000 ALTER TABLE `judge` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `judgement`
--

LOCK TABLES `judgement` WRITE;
/*!40000 ALTER TABLE `judgement` DISABLE KEYS */;
INSERT INTO `judgement` VALUES (1,101,'2023-05-20','Guilty','The court found the accused guilty based on witness and documentary evidence.'),(2,103,'2023-04-20','Allowed','The plaintiff was granted relief under the contractual agreement.'),(3,105,'2022-07-25','Guilty','The accused was found guilty of fraudulent activities.'),(4,107,'2023-03-10','Allowed','The consumer complaint was accepted and compensation was awarded.'),(5,109,'2024-05-20','Guilty','The accused was found responsible for unauthorized data access.'),(6,101,'2023-05-25','Sentenced','The court issued the final sentence after considering all evidence.'),(7,103,'2023-04-25','Compensation Awarded','Compensation was awarded to the plaintiff for contractual losses.'),(8,105,'2022-07-30','Penalty Imposed','A financial penalty was imposed on the accused.'),(9,107,'2023-03-15','Compensation Awarded','The defendant was directed to compensate the complainant.'),(10,109,'2024-06-01','Penalty Imposed','The court imposed a penalty for the violation of data protection requirements.'),(11,102,'2026-10-07','Allowed','Case decided in favour of plaintiff');
/*!40000 ALTER TABLE `judgement` ENABLE KEYS */;
UNLOCK TABLES;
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
-- Dumping data for table `lawyer`
--

LOCK TABLES `lawyer` WRITE;
/*!40000 ALTER TABLE `lawyer` DISABLE KEYS */;
INSERT INTO `lawyer` VALUES (1,'Adv. Sagar Joshi','Senior Advocate',9810000001),(2,'Adv. Priyanka Shah','Advocate',9810000002),(3,'Adv. Nitin More','Corporate Lawyer',9810000003),(4,'Adv. Riya Desai','Family Lawyer',9810000004),(5,'Adv. Amit Kulkarni','Criminal Lawyer',9810000005),(6,'Adv. Snehal Patil','Civil Lawyer',9810000006),(7,'Adv. Tejas Pawar','Consumer Lawyer',9810000007),(8,'Adv. Neelam Jadhav','Labour Lawyer',9810000008),(9,'Adv. Harsh Vaidya','Cyber Lawyer',9810000009),(10,'Adv. Rohit Bapat','Property Lawyer',9810000010);
/*!40000 ALTER TABLE `lawyer` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-11-29 21:32:09
