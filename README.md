# Sentinel Killswitch (Android)

Herramienta de código abierto para el **formateo rápido y la protección de datos personales** en dispositivos Android (Android 8.0 / API 26 o superior). Diseñada por **KirkinX** exclusivamente para la autoprotección de información privada ante robo, extravío o acceso físico no autorizado, mediante el protocolo nativo `DevicePolicyManager` del sistema operativo.

El proyecto compila **dos variantes independientes** desde un mismo código fuente mediante *Product Flavors*:

1. **Sentinel Killswitch (Versión Directa):** Interfaz oscura minimalista con botón de emergencia y doble verificación de PIN.
2. **Calculadora (Modo Sigilo):** Calculadora completamente funcional que oculta el protocolo de emergencia tras un disparador matemático secreto (`PIN + PIN =`).

---

## Características Técnicas

* **Destrucción criptográfica nativa:** Invoca `DevicePolicyManager.wipeData(WIPE_EXTERNAL_STORAGE)` para eliminar las llaves de cifrado en hardware del almacenamiento interno y ordenar el formateo de la tarjeta MicroSD externa.
* **Cero rastros de PIN en texto plano:** El código de emergencia se almacena exclusivamente como hash **SHA-256** en almacenamiento privado local.
* **Doble confirmación anti-errores:** Requiere confirmación explícita antes de disparar el protocolo para evitar activaciones accidentales.
* **100% Offline:** La aplicación no solicita permisos de internet, no contiene rastreadores ni envía telemetría a servidores externos.

---

## Instalación y Uso

### 1. Descarga
Descarga el archivo `.apk` de la variante que prefieras (`Sentinel-Direct` o `Sentinel-Calculator`) e instálalo en tu dispositivo Android (habilita la instalación de fuentes desconocidas si el sistema lo solicita).

### 2. Configuración inicial
Al abrir la aplicación por primera vez:
1. **Permiso de Administrador:** Autoriza el permiso de *Administrador del dispositivo* cuando aparezca la ventana emergente (requisito obligatorio de Android para ejecutar el borrado).
2. **PIN Secreto:** Crea un PIN numérico de al menos 4 dígitos.

### 3. Ejecución del protocolo
* **En Sentinel (Directa):** Toca el botón circular **EMERGENCIA** e ingresa tu PIN dos veces consecutivas.
* **En Calculadora (Sigilo):** Usa la app normalmente para cálculos diarios. Para activar el protocolo, escribe `TU_PIN+TU_PIN` y presiona `=` (ejemplo: `4821+4821=`), luego confirma en la ventana de seguridad.

### 4. Desinstalación
Por seguridad del sistema Android, para desinstalar la aplicación primero debes desactivar su permiso en:
**Ajustes → Seguridad / Privacidad → Aplicaciones de administración de dispositivos → Sentinel Admin (Desactivar)**.

---

## Política de Privacidad y Seguridad

* **Cero recolección de datos:** Esta aplicación no recopila, almacena en la nube ni transmite datos personales, ubicación, identificadores del dispositivo ni registros de uso.
* **Almacenamiento interno vs. MicroSD:** En dispositivos Android 8.0+ con cifrado basado en archivos (FBE), el borrado destruye las llaves criptográficas de la memoria interna, volviendo los datos locales irrecuperables incluso ante extracción física. En tarjetas MicroSD externas **no cifradas**, el sistema ejecuta un formateo estándar; por doctrina de seguridad, se recomienda no almacenar archivos críticos en tarjetas SD sin cifrar.
* **Respaldos en la nube:** Sentinel destruye únicamente la información almacenada localmente en el dispositivo físico. No elimina copias de seguridad sincronizadas previamente en servicios externos (Google Drive, WhatsApp Cloud, fotos en la nube, etc.).

---

## Exención de Responsabilidad Legal (Disclaimer)

**LEA ATENTAMENTE ANTES DE DESCARGAR, INSTALAR O UTILIZAR ESTE SOFTWARE:**

1. **Finalidad exclusiva de privacidad y formateo rápido:** Este software ha sido desarrollado únicamente como una herramienta técnica de código abierto para el formateo rápido y la protección de datos personales en dispositivos propios (por ejemplo, prevención ante robo, extravío o acceso físico no autorizado).
2. **Prohibición de uso ilícito y deslinde por destrucción de pruebas:** Esta aplicación **NO** ha sido diseñada, promovida ni autorizada para fines ilegales, encubrimiento de delitos, obstrucción a la justicia, ocultamiento o eliminación de evidencia digital o pruebas requeridas por autoridades judiciales o policiales. Cualquier uso con tales fines contraviene el propósito del proyecto.
3. **Neutralidad del desarrollador y responsabilidad exclusiva del usuario:** El autor y los colaboradores se limitan estrictamente a desarrollar y publicar el código fuente como una herramienta de propósito general. No tienen control, supervisión, conocimiento ni participación alguna sobre cómo terceros descargan, configuran o utilizan la aplicación. Cada usuario es el **único y exclusivo responsable**, en el ámbito civil y penal, del uso que haga de este software y del cumplimiento de las leyes vigentes en su jurisdicción.
4. **Pérdida irreversible de datos y entrega "TAL CUAL" (AS IS):** El efecto técnico del software es la eliminación permanente e irrecuperable de todos los datos locales del dispositivo. Se proporciona **"TAL CUAL" (AS IS)**, sin garantías de ningún tipo, expresas o implícitas. El autor y los colaboradores se deslinden de toda responsabilidad por pérdida accidental o intencional de información, daños al dispositivo o cualquier perjuicio directo o indirecto derivado de su uso.
