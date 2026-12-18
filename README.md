## Base de datos

La base de datos es MySQL y se administra con phpMyAdmin (XAMPP).
Para usar el programa, primero se debe importar el script que está más abajo:


SCRIPT!

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de datos: `friendbreaker`
--
CREATE DATABASE IF NOT EXISTS `friendbreaker` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE `friendbreaker`;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `juego`
--

CREATE TABLE IF NOT EXISTS `juego` (
  `id_juego` int(11) NOT NULL AUTO_INCREMENT,
  `nombre` varchar(40) NOT NULL,
  `juga_min` int(11) NOT NULL,
  `juga_max` int(11) NOT NULL,
  `puntos_base` int(11) NOT NULL,
  PRIMARY KEY (`id_juego`),
  UNIQUE KEY `nombre` (`nombre`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_spanish_ci;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `jugador`
--

CREATE TABLE IF NOT EXISTS `jugador` (
  `id_jugador` int(11) NOT NULL AUTO_INCREMENT,
  `nickname` varchar(30) NOT NULL,
  `pts` int(11) NOT NULL DEFAULT 0,
  `prestigio` int(11) NOT NULL DEFAULT 0,
  PRIMARY KEY (`id_jugador`),
  UNIQUE KEY `nickname` (`nickname`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_spanish_ci;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `parti`
--

CREATE TABLE IF NOT EXISTS `parti` (
  `id_parti` int(11) NOT NULL AUTO_INCREMENT,
  `partida_id_partida` int(11) NOT NULL,
  `jugador_id_jugador` int(11) NOT NULL,
  `ganador` tinyint(1) NOT NULL,
  PRIMARY KEY (`id_parti`),
  KEY `parti_jugador_fk` (`jugador_id_jugador`),
  KEY `parti_partida_fk` (`partida_id_partida`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_spanish_ci;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `partida`
--

CREATE TABLE IF NOT EXISTS `partida` (
  `id_partida` int(11) NOT NULL AUTO_INCREMENT,
  `estado` varchar(20) NOT NULL,
  `tipo` int(11) NOT NULL,
  `comentario` varchar(200) DEFAULT NULL,
  `dificultad` varchar(40) DEFAULT NULL,
  `juego_id_juego` int(11) NOT NULL,
  PRIMARY KEY (`id_partida`),
  KEY `partida_juego_fk` (`juego_id_juego`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_spanish_ci;

--
-- Restricciones para tablas volcadas
--

--
-- Filtros para la tabla `parti`
--
ALTER TABLE `parti`
  ADD CONSTRAINT `parti_jugador_fk` FOREIGN KEY (`jugador_id_jugador`) REFERENCES `jugador` (`id_jugador`),
  ADD CONSTRAINT `parti_partida_fk` FOREIGN KEY (`partida_id_partida`) REFERENCES `partida` (`id_partida`);

--
-- Filtros para la tabla `partida`
--
ALTER TABLE `partida`
  ADD CONSTRAINT `partida_juego_fk` FOREIGN KEY (`juego_id_juego`) REFERENCES `juego` (`id_juego`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
