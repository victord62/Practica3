CREATE DATABASE IF NOT EXISTS uchoteles;
USE uchoteles;

DROP TABLE IF EXISTS DatosCliente;
DROP TABLE IF EXISTS DatosPago;
DROP TABLE IF EXISTS Habitacion;
DROP TABLE IF EXISTS Reserva;
DROP TABLE IF EXISTS ReservaHabitacion;
DROP TABLE IF EXISTS Hotel;
DROP TABLE IF EXISTS ReservaHotel;

CREATE TABLE DatosCliente (
	dni CHAR(9) PRIMARY KEY,
	nombre VARCHAR(128) NOT NULL,
	primerApellido VARCHAR(128) NOT NULL,
	segundoApellido VARCHAR(128) NULL,
	email VARCHAR(255) NOT NULL
);

CREATE TABLE DatosPago (
	numTarjeta VARCHAR(19) PRIMARY KEY,
	cvc VARCHAR(4) NOT NULL,
	mesCaducidad TINYINT NOT NULL,
	anhoCaducidad SMALLINT NOT NULL,
	proveedor ENUM('MASTERCARD', 'VISA', 'AMERICAN_EXPRESS') NOT NULL,
	tipo ENUM('CREDITO', 'DEBITO') NOT NULL
);

CREATE TABLE Habitacion (
	idHabitacion INT UNSIGNED PRIMARY KEY,
	precioPorNoche DOUBLE NOT NULL,
	existentes INT NOT NULL,
	tipo ENUM('INDIVIDUAL', 'DOBLE', 'JUNIOR_SUITE', 'SUITE') NOT NULL
);

CREATE TABLE Reserva (
	idReserva INT UNSIGNED PRIMARY KEY,
	fechaRealizacion DATETIME NOT NULL,
	fechaEntrada DATE NOT NULL,
	fechaSalida DATE NOT NULL,
	datosCliente CHAR(9) NOT NULL
		REFERENCES DatosCliente(dni),
	datosPago VARCHAR(19) NOT NULL
		REFERENCES DatosPago(numTarjeta)
);

CREATE TABLE ReservaHabitacion (
	idReserva INT UNSIGNED NOT NULL
		REFERENCES Reserva(idReserva),
	idHabitacion INT UNSIGNED NOT NULL
		REFERENCES Habitacion(idHabitacion),
	numHabitaciones SMALLINT NOT NULL,
	precioPorHabitacion DOUBLE NOT NULL,
	PRIMARY KEY (idReserva, idHabitacion)
);

CREATE TABLE Hotel (
	idHotel INT UNSIGNED PRIMARY KEY,
	nombre VARCHAR(255) NOT NULL,
	direccion VARCHAR(255) NOT NULL,
	localidad VARCHAR(255) NOT NULL,
	categoria ENUM('STARS_1', 'STARS_2', 'STARS_3', 'STARS_4', 'STARS_5') NOT NULL
);

CREATE TABLE ReservaHotel (
	idReserva INT UNSIGNED NOT NULL
		REFERENCES Reserva(idReserva),
	idHotel INT UNSIGNED NOT NULL
		REFERENCES Hotel(idHotel),
	PRIMARY KEY (idReserva, idHotel)
);
