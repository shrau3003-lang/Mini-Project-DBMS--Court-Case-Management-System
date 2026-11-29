-- Court Case Management System
-- SQL queries extracted and organized from the uploaded MySQL transcript.
-- Database: DBMS_miniProject / dbms_miniproject
-- Tables: Cases, Court, Judge, Lawyer, Client, Hearing, Judgement,
--         Cases_Lawyer, Cases_Client, Deleted_Cases

USE dbms_miniproject;

-- =========================================================
-- 1. BASIC SELECT QUERIES
-- =========================================================

-- 1. Display all pending cases
SELECT *
FROM Cases
WHERE CaseStatus = 'Pending';

-- 2. Display all civil cases
SELECT *
FROM Cases
WHERE CaseType = 'Civil';

-- 3. Display hearings having a next date, sorted by next date
SELECT *
FROM Hearing
WHERE NextDt IS NOT NULL
ORDER BY NextDt;

-- 4. Display hearings with next dates later than the current date
SELECT *
FROM Hearing
WHERE NextDt > SYSDATE()
ORDER BY NextDt;

-- 5. Search cases by a party name
SELECT *
FROM Cases
WHERE CaseTitle LIKE '%Pooja%';

-- =========================================================
-- 2. JOIN QUERIES
-- =========================================================

-- 6. Display case details with court and judge names
SELECT c.CaseId, c.CaseTitle, c.CaseType, c.CaseStatus,
       co.CourtName, j.JudgeName
FROM Cases c
JOIN Court co ON c.CourtId = co.CourtId
JOIN Judge j ON c.JudgeId = j.JudgeId;

-- 7. Display judges working in the same court
SELECT c.CourtName,
       j1.JudgeName AS Judge1,
       j2.JudgeName AS Judge2
FROM Judge j1
JOIN Judge j2
  ON j1.CourtId = j2.CourtId
 AND j1.JudgeId < j2.JudgeId
JOIN Court c ON j1.CourtId = c.CourtId;

-- 8. Display lawyers assigned to each case
SELECT c.CaseId, c.CaseTitle, l.LawyerName
FROM Cases c
JOIN Cases_Lawyer cl ON c.CaseId = cl.CaseId
JOIN Lawyer l ON cl.LawyerId = l.LawyerId;

-- 9. Display judgement details with case titles
SELECT j.JudgementId, j.CaseId, c.CaseTitle,
       j.JudgementDt, j.Decision
FROM Judgement j
JOIN Cases c ON j.CaseId = c.CaseId;

-- 10. Display the latest hearing date for each case, with court and judge
SELECT c.CaseId, c.CaseTitle, co.CourtName, j.JudgeName,
       c.CaseStatus, h.NextDt
FROM Cases c
JOIN Court co ON c.CourtId = co.CourtId
JOIN Judge j ON c.JudgeId = j.JudgeId
LEFT JOIN Hearing h ON c.CaseId = h.CaseId
WHERE h.NextDt = (
    SELECT MAX(h2.NextDt)
    FROM Hearing h2
    WHERE h2.CaseId = c.CaseId
);

-- 11. Display all cases associated with a particular client (ClientId = 4)
SELECT cl.ClientName, c.CaseId, c.CaseTitle,
       c.CaseType, c.CaseStatus
FROM Client cl
JOIN Cases_Client cc ON cl.ClientId = cc.ClientId
JOIN Cases c ON cc.CaseId = c.CaseId
WHERE cl.ClientId = 4;

-- 12. Display all cases assigned to a particular lawyer (LawyerId = 6)
SELECT l.LawyerName, c.CaseId, c.CaseTitle,
       c.CaseType, c.CaseStatus
FROM Lawyer l
JOIN Cases_Lawyer cl ON l.LawyerId = cl.LawyerId
JOIN Cases c ON cl.CaseId = c.CaseId
WHERE l.LawyerId = 6;

-- 13. Display pending cases with their hearing dates and statuses
SELECT c.CaseId, c.CaseTitle, c.CaseType,
       h.NextDt, h.HearingStatus
FROM Cases c
JOIN Hearing h ON c.CaseId = h.CaseId
WHERE c.CaseStatus = 'Pending'
  AND h.NextDt IS NOT NULL
ORDER BY h.NextDt;

-- =========================================================
-- 3. AGGREGATE, GROUP BY AND DATE QUERIES
-- =========================================================

-- 14. Count total cases
SELECT COUNT(*) AS TotalCases
FROM Cases;

-- 15. Find courts having more than one case
SELECT co.CourtName, COUNT(c.CaseId) AS TotalCases
FROM Court co
JOIN Cases c ON co.CourtId = c.CourtId
GROUP BY co.CourtId
HAVING COUNT(c.CaseId) > 1;

-- 16. Find earliest and latest judgement dates
SELECT MIN(JudgementDt) AS EarliestJudgement,
       MAX(JudgementDt) AS LatestJudgement
FROM Judgement;

-- 17. Count cases by status
SELECT CaseStatus, COUNT(*) AS TotalCases
FROM Cases
GROUP BY CaseStatus;

-- 18. Count total, pending and completed cases for each court
SELECT co.CourtName,
       COUNT(c.CaseId) AS TotalCases,
       SUM(CASE WHEN c.CaseStatus = 'Pending' THEN 1 ELSE 0 END) AS PendingCases,
       SUM(CASE WHEN c.CaseStatus = 'Completed' THEN 1 ELSE 0 END) AS CompletedCases
FROM Court co
LEFT JOIN Cases c ON co.CourtId = c.CourtId
GROUP BY co.CourtId, co.CourtName;

-- 19. Calculate how many days each pending case has been open
SELECT CaseId, CaseTitle, FilingDt,
       DATEDIFF(CURDATE(), FilingDt) AS PendingDays
FROM Cases
WHERE CaseStatus = 'Pending'
ORDER BY PendingDays DESC;

-- 20. Calculate days since filing for every case
SELECT CaseId, CaseTitle, FilingDt,
       CURDATE() AS Today,
       DATEDIFF(CURDATE(), FilingDt) AS DaysSinceFiling
FROM Cases;

-- 21. Calculate days taken to complete each completed case
SELECT c.CaseId, c.CaseTitle,
       DATEDIFF(MAX(j.JudgementDt), c.FilingDt) AS DaysToComplete
FROM Cases c
JOIN Judgement j ON c.CaseId = j.CaseId
WHERE c.CaseStatus = 'Completed'
GROUP BY c.CaseId, c.CaseTitle, c.FilingDt
ORDER BY DaysToComplete DESC;

-- =========================================================
-- 4. SUBQUERIES
-- =========================================================

-- 22. Find lawyers assigned to CaseId = 101
SELECT LawyerName
FROM Lawyer
WHERE LawyerId IN (
    SELECT LawyerId
    FROM Cases_Lawyer
    WHERE CaseId = 101
);

-- 23. Find cases that have judgement records
SELECT *
FROM Cases
WHERE CaseId IN (
    SELECT CaseId
    FROM Judgement
);

-- 24. Find cases handled by Judge Sneha Joshi
SELECT *
FROM Cases
WHERE JudgeId = (
    SELECT JudgeId
    FROM Judge
    WHERE JudgeName = 'Sneha Joshi'
);

-- =========================================================
-- 5. UPDATE QUERIES FROM THE TRANSCRIPT
-- =========================================================

-- 25. Update the contact number of ClientId = 2
UPDATE Client
SET ContNo = '9820000099'
WHERE ClientId = 2;

-- 26. Update the address of ClientId = 4
UPDATE Client
SET Address = 'Pune, Maharashtra'
WHERE ClientId = 4;

-- =========================================================
-- 6. STORED PROCEDURES
-- =========================================================

DELIMITER $$

-- 27. Get complete case details for a given CaseId
CREATE PROCEDURE GetCaseDetails(IN p_CaseId INT)
BEGIN
    SELECT c.CaseId, c.CaseTitle, c.CaseType, c.CaseDis,
           c.FilingDt, c.CaseStatus, co.CourtName, co.CourtType,
           co.location, j.JudgeName, j.designation, l.LawyerName
    FROM Cases c
    JOIN Court co ON c.CourtId = co.CourtId
    JOIN Judge j ON c.JudgeId = j.JudgeId
    JOIN Cases_Lawyer cl ON c.CaseId = cl.CaseId
    JOIN Lawyer l ON cl.LawyerId = l.LawyerId
    WHERE c.CaseId = p_CaseId;
END $$

-- 28. Add a hearing record
CREATE PROCEDURE AddHearing(
    IN p_HearingId INT,
    IN p_CaseId INT,
    IN p_HearingTime TIME,
    IN p_CourtRoom VARCHAR(10),
    IN p_NextDt DATE,
    IN p_HearingStatus VARCHAR(50),
    IN p_Proceeding VARCHAR(150),
    IN p_HearingDt DATE
)
BEGIN
    INSERT INTO Hearing
        (HearingId, CaseId, HearingTime, CourtRoom, NextDt,
         HearingStatus, Proceeding, HearingDt)
    VALUES
        (p_HearingId, p_CaseId, p_HearingTime, p_CourtRoom, p_NextDt,
         p_HearingStatus, p_Proceeding, p_HearingDt);
END $$

-- 29. Generate a case report for a given client
CREATE PROCEDURE GetClientCaseReport(IN p_ClientId INT)
BEGIN
    SELECT cl.ClientId, cl.ClientName, cl.Role, cl.ContNo,
           c.CaseId, c.CaseTitle, c.CaseType, c.FilingDt,
           c.CaseStatus, co.CourtName, j.JudgeName
    FROM Client cl
    JOIN Cases_Client cc ON cl.ClientId = cc.ClientId
    JOIN Cases c ON cc.CaseId = c.CaseId
    JOIN Court co ON c.CourtId = co.CourtId
    JOIN Judge j ON c.JudgeId = j.JudgeId
    WHERE cl.ClientId = p_ClientId
    ORDER BY c.FilingDt;
END $$

DELIMITER ;

-- Procedure calls shown in the transcript:
-- CALL GetCaseDetails(107);
-- CALL AddHearing(22, 101, '11:00:00', 'C-4', '2026-11-15',
--                 'Pending', 'Case hearing scheduled', '2026-10-20');
-- CALL GetClientCaseReport(8);
-- CALL GetClientCaseReport(4);

-- =========================================================
-- 7. FUNCTIONS
-- =========================================================

DELIMITER $$

-- 30. Return the number of hearings for a case
CREATE FUNCTION TotalHearings(p_CaseId INT)
RETURNS INT
DETERMINISTIC
READS SQL DATA
BEGIN
    DECLARE total INT;
    SELECT COUNT(*) INTO total
    FROM Hearing
    WHERE CaseId = p_CaseId;
    RETURN total;
END $$

-- 31. Return the age in days of a pending case
CREATE FUNCTION PendingCaseAge(p_CaseId INT)
RETURNS INT
DETERMINISTIC
READS SQL DATA
BEGIN
    DECLARE age INT;
    SELECT DATEDIFF(CURDATE(), FilingDt) INTO age
    FROM Cases
    WHERE CaseId = p_CaseId
      AND CaseStatus = 'Pending';
    RETURN age;
END $$

DELIMITER ;

-- Function calls shown in the transcript:
-- SELECT TotalHearings(101) AS Total_Hearings;
-- SELECT PendingCaseAge(102) AS PendingDays;

-- =========================================================
-- 8. DELETED CASE ARCHIVE AND TRIGGERS
-- =========================================================

-- The transcript creates this archive table before creating the trigger.
CREATE TABLE IF NOT EXISTS Deleted_Cases (
    CaseId INT,
    CourtId INT,
    JudgeId INT,
    CaseTitle VARCHAR(100),
    CaseType VARCHAR(50),
    CaseDis VARCHAR(50),
    FilingDt DATE,
    CaseStatus VARCHAR(50),
    DeletedAt DATETIME
);

DELIMITER $$

-- 32. Archive a case after it is deleted
CREATE TRIGGER AfterCaseDelete
AFTER DELETE ON Cases
FOR EACH ROW
BEGIN
    INSERT INTO Deleted_Cases
        (CaseId, CourtId, JudgeId, CaseTitle, CaseType,
         CaseDis, FilingDt, CaseStatus, DeletedAt)
    VALUES
        (OLD.CaseId, OLD.CourtId, OLD.JudgeId, OLD.CaseTitle,
         OLD.CaseType, OLD.CaseDis, OLD.FilingDt, OLD.CaseStatus, NOW());
END $$

-- 33. Mark a case as completed after a judgement is inserted
CREATE TRIGGER AfterJudgementInsert
AFTER INSERT ON Judgement
FOR EACH ROW
BEGIN
    UPDATE Cases
    SET CaseStatus = 'Completed'
    WHERE CaseId = NEW.CaseId;
END $$

DELIMITER ;

-- =========================================================
-- 9. FOREIGN KEY CASCADE CHANGES FROM THE TRANSCRIPT
-- =========================================================
-- These ALTER statements reflect the changes recorded in the transcript.
-- Run them only if the foreign keys have not already been changed to CASCADE.

-- ALTER TABLE Cases_Client DROP FOREIGN KEY cases_client_ibfk_1;
-- ALTER TABLE Cases_Client
--     ADD CONSTRAINT cases_client_ibfk_1
--     FOREIGN KEY (CaseId) REFERENCES Cases(CaseId) ON DELETE CASCADE;

-- ALTER TABLE Cases_Lawyer DROP FOREIGN KEY cases_lawyer_ibfk_1;
-- ALTER TABLE Cases_Lawyer
--     ADD CONSTRAINT cases_lawyer_ibfk_1
--     FOREIGN KEY (CaseId) REFERENCES Cases(CaseId) ON DELETE CASCADE;

-- ALTER TABLE Hearing DROP FOREIGN KEY hearing_ibfk_1;
-- ALTER TABLE Hearing
--     ADD CONSTRAINT hearing_ibfk_1
--     FOREIGN KEY (CaseId) REFERENCES Cases(CaseId) ON DELETE CASCADE;

-- ALTER TABLE Judgement DROP FOREIGN KEY judgement_ibfk_1;
-- ALTER TABLE Judgement
--     ADD CONSTRAINT judgement_ibfk_1
--     FOREIGN KEY (CaseId) REFERENCES Cases(CaseId) ON DELETE CASCADE;

-- =========================================================
-- 10. OTHER COMMANDS RECORDED IN THE TRANSCRIPT
-- =========================================================
-- The transcript also included a manual delete sequence for CaseId = 110.
-- It is kept commented to avoid accidentally deleting data when this file runs.
--
-- DELETE FROM Cases_Client WHERE CaseId = 110;
-- DELETE FROM Cases_Lawyer WHERE CaseId = 110;
-- DELETE FROM Hearing WHERE CaseId = 110;
-- DELETE FROM Judgement WHERE CaseId = 110;
-- DELETE FROM Cases WHERE CaseId = 110;
--
-- Display archived cases:
-- SELECT * FROM Deleted_Cases;
