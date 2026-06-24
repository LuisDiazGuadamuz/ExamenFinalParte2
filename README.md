# 🐄 Rotación de Ganado en Potreros

**RotacionGanadoApp** es una aplicación móvil desarrollada para Android como proyecto universitario, cuyo objetivo es facilitar la gestión de la rotación de ganado en potreros mediante el registro de lotes, el control de estados de ocupación y la consulta del historial de rotaciones.

La aplicación permite administrar potreros mediante operaciones CRUD (crear, consultar, actualizar y eliminar), registrar información relevante como nombre, área, fecha de creación, fotografías y videos, así como gestionar el ciclo de rotación del ganado utilizando un sistema de estados que representa la disponibilidad de cada potrero.

El sistema implementa un modelo de rotación basado en tres estados principales:

* 🟢 **Disponible:** Potrero recuperado y listo para recibir ganado.
* 🔴 **Con ganado:** Potrero actualmente ocupado durante un período de cinco días.
* 🟠 **En recuperación:** Potrero en descanso durante quince días antes de volver a estar disponible.

Además, incorpora una consulta histórica mediante selección de fechas, permitiendo visualizar el estado de la finca en cualquier momento y revisar el historial completo de rotación de cada potrero.

Toda la información se almacena localmente utilizando **Room ORM** sobre **SQLite**, garantizando el funcionamiento sin conexión a Internet. El proyecto fue desarrollado siguiendo una arquitectura basada en **MVVM**, empleando **Kotlin**, **XML Views**, **RecyclerView**, **ViewBinding**, **Corrutinas**, **Flow/StateFlow** y los componentes de **Material Design** para ofrecer una interfaz moderna, intuitiva y de fácil uso.

Este proyecto fue desarrollado con fines académicos como parte del curso de Desarrollo de Aplicaciones Móviles, aplicando buenas prácticas de programación, persistencia de datos, arquitectura de software y diseño de interfaces para Android.
