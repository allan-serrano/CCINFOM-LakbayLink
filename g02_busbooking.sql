-- MySQL Workbench Forward Engineering

SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0;
SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';

-- -----------------------------------------------------
-- Schema mydb
-- -----------------------------------------------------
-- -----------------------------------------------------
-- Schema g02_busbooking
-- -----------------------------------------------------
DROP SCHEMA IF EXISTS `g02_busbooking` ;

-- -----------------------------------------------------
-- Schema g02_busbooking
-- -----------------------------------------------------
CREATE SCHEMA IF NOT EXISTS `g02_busbooking` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci ;
USE `g02_busbooking` ;

-- -----------------------------------------------------
-- Table `g02_busbooking`.`passengers`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `g02_busbooking`.`passengers` (
  `passno` VARCHAR(12) NOT NULL,
  `fullname` VARCHAR(120) NOT NULL,
  `phone` VARCHAR(20) NOT NULL,
  `email` VARCHAR(120) NULL DEFAULT NULL,
  PRIMARY KEY (`passno`),
  INDEX `ix_pass_name` (`fullname` ASC) VISIBLE,
  INDEX `ix_pass_phone` (`phone` ASC) VISIBLE)
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_0900_ai_ci;


-- -----------------------------------------------------
-- Table `g02_busbooking`.`operators`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `g02_busbooking`.`operators` (
  `opno` VARCHAR(8) NOT NULL,
  `opname` VARCHAR(100) NOT NULL,
  `phone` VARCHAR(20) NOT NULL,
  `opstat` ENUM('Active', 'Inactive') NOT NULL DEFAULT 'Active',
  PRIMARY KEY (`opno`))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_0900_ai_ci;


-- -----------------------------------------------------
-- Table `g02_busbooking`.`buses`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `g02_busbooking`.`buses` (
  `plateno` VARCHAR(12) NOT NULL,
  `opno` VARCHAR(8) NOT NULL,
  `fleetno` VARCHAR(12) NOT NULL,
  `bustype` ENUM('Seated', 'Sleeper') NOT NULL,
  `capacity` SMALLINT UNSIGNED NOT NULL,
  `busstat` ENUM('Active', 'Maintenance', 'Retired') NOT NULL DEFAULT 'Active',
  PRIMARY KEY (`plateno`),
  UNIQUE INDEX `uq_bus_fleet` (`opno` ASC, `fleetno` ASC) VISIBLE,
  CONSTRAINT `fk_bus_op`
    FOREIGN KEY (`opno`)
    REFERENCES `g02_busbooking`.`operators` (`opno`)
    ON DELETE RESTRICT
    ON UPDATE RESTRICT)
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_0900_ai_ci;


-- -----------------------------------------------------
-- Table `g02_busbooking`.`trips`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `g02_busbooking`.`trips` (
  `tripno` VARCHAR(12) NOT NULL,
  `plateno` VARCHAR(12) NOT NULL,
  `orgcode` VARCHAR(8) NOT NULL,
  `orgname` VARCHAR(100) NOT NULL,
  `orgcity` VARCHAR(80) NOT NULL,
  `dstcode` VARCHAR(8) NOT NULL,
  `dstname` VARCHAR(100) NOT NULL,
  `dstcity` VARCHAR(80) NOT NULL,
  `departs` DATETIME NOT NULL,
  `arrives` DATETIME NOT NULL,
  `fare` DECIMAL(10,2) NOT NULL,
  `tripstat` ENUM('Scheduled', 'Departed', 'Completed', 'Cancelled') NOT NULL DEFAULT 'Scheduled',
  PRIMARY KEY (`tripno`),
  INDEX `ix_trip_bus_time` (`plateno` ASC, `departs` ASC, `arrives` ASC) VISIBLE,
  INDEX `ix_trip_depart` (`departs` ASC) VISIBLE,
  INDEX `ix_trip_route` (`orgcode` ASC, `dstcode` ASC, `departs` ASC) VISIBLE,
  CONSTRAINT `fk_trip_bus`
    FOREIGN KEY (`plateno`)
    REFERENCES `g02_busbooking`.`buses` (`plateno`)
    ON DELETE RESTRICT
    ON UPDATE RESTRICT)
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_0900_ai_ci;


-- -----------------------------------------------------
-- Table `g02_busbooking`.`bookings`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `g02_busbooking`.`bookings` (
  `bookno` VARCHAR(12) NOT NULL,
  `passno` VARCHAR(12) NOT NULL,
  `tripno` VARCHAR(12) NOT NULL,
  `seatno` SMALLINT UNSIGNED NOT NULL,
  `bookedat` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `bookstat` ENUM('Reserved', 'Paid', 'Cancelled') NOT NULL DEFAULT 'Reserved',
  `quotfare` DECIMAL(10,2) NOT NULL,
  `paidat` DATETIME NULL DEFAULT NULL,
  `paymeth` ENUM('Cash', 'GCash', 'Card') NULL DEFAULT NULL,
  `payref` VARCHAR(30) NULL DEFAULT NULL,
  PRIMARY KEY (`bookno`),
  UNIQUE INDEX `uq_booking_receipt` (`payref` ASC) VISIBLE,
  UNIQUE INDEX `uq_booking_active_seat` (`tripno` ASC) VISIBLE,
  UNIQUE INDEX `uq_booking_active_pass` (`tripno` ASC) VISIBLE,
  INDEX `ix_booking_pass` (`passno` ASC) VISIBLE,
  INDEX `ix_booking_created` (`bookedat` ASC) VISIBLE,
  INDEX `ix_booking_paid` (`paidat` ASC) VISIBLE,
  CONSTRAINT `fk_booking_pass`
    FOREIGN KEY (`passno`)
    REFERENCES `g02_busbooking`.`passengers` (`passno`)
    ON DELETE RESTRICT
    ON UPDATE RESTRICT,
  CONSTRAINT `fk_booking_trip`
    FOREIGN KEY (`tripno`)
    REFERENCES `g02_busbooking`.`trips` (`tripno`)
    ON DELETE RESTRICT
    ON UPDATE RESTRICT)
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_0900_ai_ci;


-- -----------------------------------------------------
-- Table `g02_busbooking`.`sleeper`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `g02_busbooking`.`sleeper` (
  `plateno` VARCHAR(12) NOT NULL,
  `berthlen` DECIMAL(5,2) NOT NULL,
  `berthwid` DECIMAL(5,2) NOT NULL,
  PRIMARY KEY (`plateno`),
  INDEX `fk_sleeper_buses1_idx` (`plateno` ASC) VISIBLE,
  CONSTRAINT `fk_sleeper_buses1`
    FOREIGN KEY (`plateno`)
    REFERENCES `g02_busbooking`.`buses` (`plateno`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `g02_busbooking`.`sleeperchecks`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `g02_busbooking`.`sleeperchecks` (
  `checkno` VARCHAR(12) NOT NULL,
  `plateno` VARCHAR(12) NOT NULL,
  `checkdt` DATE NOT NULL,
  `checker` VARCHAR(100) NOT NULL,
  `result` ENUM('Pass', 'Fail') NOT NULL,
  `notes` VARCHAR(255) NULL DEFAULT NULL,
  PRIMARY KEY (`checkno`),
  INDEX `fk_sleeperchecks_sleeper1_idx` (`plateno` ASC) VISIBLE,
  CONSTRAINT `fk_sleeperchecks_sleeper1`
    FOREIGN KEY (`plateno`)
    REFERENCES `g02_busbooking`.`sleeper` (`plateno`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_0900_ai_ci;


-- -----------------------------------------------------
-- Table `g02_busbooking`.`seated`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `g02_busbooking`.`seated` (
  `plateno` VARCHAR(12) NOT NULL,
  `pitchcm` DECIMAL(5,2) NOT NULL,
  `recldeg` DECIMAL(5,2) NOT NULL,
  PRIMARY KEY (`plateno`),
  INDEX `fk_seated_buses1_idx` (`plateno` ASC) VISIBLE,
  CONSTRAINT `fk_seated_buses1`
    FOREIGN KEY (`plateno`)
    REFERENCES `g02_busbooking`.`buses` (`plateno`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
ENGINE = InnoDB;


SET SQL_MODE=@OLD_SQL_MODE;
SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS;
SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS;
