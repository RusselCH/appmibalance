# MiBalance - App de Gestión Financiera Personal

![Android](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/kotlin-%230095D5.svg?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![Room](https://img.shields.io/badge/Room-0F9D58?style=for-the-badge&logo=android&logoColor=white)

Una aplicación Android moderna desarrollada en Kotlin para la gestión de finanzas personales, construida con Jetpack Compose y arquitectura MVVM.

## 📱 Características Principales

### 💰 Gestión Financiera
- **Dashboard Intuitivo** - Visualización del saldo total, ingresos y gastos
- **Transacciones Completas** - Agregar, editar y eliminar transacciones
- **Categorías Personalizables** - Sistema dinámico de categorías por tipo
- **Reportes Visuales** - Gráficos de distribución por categoría
- **Persistencia de Datos** - Base de datos local con Room

### 🎨 Interfaz de Usuario
- **Material Design 3** - UI moderna y consistente
- **Navegación Estilo Instagram** - Barra inferior con 4 pestañas principales
- **Tema Adaptativo** - Soporte para modo claro y oscuro
- **Responsive Design** - Adaptable a diferentes tamaños de pantalla

### 🏗️ Arquitectura Técnica
- **MVVM Pattern** - Separación clara de responsabilidades
- **Room Database** - Base de datos local SQLite
- **Coroutines & Flow** - Programación asíncrona reactiva
- **Jetpack Compose** - UI declarativa moderna
- **Navigation Component** - Navegación entre pantallas

## 📸 Capturas de Pantalla

### Dashboard Principal
- Visualización de saldo, ingresos y gastos
- Lista de transacciones recientes
- Acciones rápidas (editar/eliminar)

### Gestión de Transacciones
- Formulario completo con validaciones
- Selector de fecha nativo
- Dropdown dinámico de categorías
- Soporte para edición

### Categorías Personalizadas
- Crear categorías por tipo (Ingreso/Gasto)
- Filtros por tipo con tabs
- Eliminar categorías con confirmación

### Reportes Visuales
- Gráfico de barras con Canvas nativo
- Distribución por categoría
- Estadísticas detalladas

## 🛠️ Tecnologías Utilizadas

### Core
- **Kotlin** - Lenguaje de programación principal
- **Android SDK** - Plataforma de desarrollo
- **Jetpack Compose** - Framework de UI declarativa

### Arquitectura
- **MVVM** - Patrón de arquitectura
- **Repository Pattern** - Abstracción de datos
- **ViewModel** - Gestión de estado de UI
- **StateFlow** - Estado reactivo

### Base de Datos
- **Room** - ORM para SQLite
- **KSP** - Procesamiento de anotaciones
- **Type Converters** - Conversión de tipos personalizados

### Navegación y UI
- **Navigation Compose** - Navegación entre pantallas
- **Material 3** - Sistema de diseño
- **Material Icons Extended** - Iconografía completa

### Async Programming
- **Coroutines** - Programación asíncrona
- **Flow** - Streams reactivos
- **StateFlow** - Estado observable

## 📁 Estructura del Proyecto

```
app/src/main/java/com/example/appmisbalances/
├── data/
│   ├── dao/
│   │   ├── TransaccionDao.kt          # DAO para transacciones
│   │   └── CategoriaDao.kt            # DAO para categorías
│   ├── database/
│   │   └── AppDatabase.kt             # Configuración Room
│   ├── model/
│   │   ├── Transaccion.kt             # Entidad transacción
│   │   ├── Categoria.kt               # Entidad categoría
│   │   └── TipoTransaccion.kt         # Enum para tipos
│   └── repository/
│       ├── TransaccionRepository.kt   # Repositorio transacciones
│       └── CategoriaRepository.kt     # Repositorio categorías
├── ui/
│   ├── navigation/
│   │   ├── NavGraph.kt               # Rutas de navegación
│   │   └── BottomNavItem.kt          # Items navegación inferior
│   ├── screens/
│   │   ├── DashboardScreen.kt        # Pantalla principal
│   │   ├── TransaccionFormScreen.kt  # Formulario transacciones
│   │   ├── CategoriasScreen.kt       # Gestión categorías
│   │   └── ReportesScreen.kt         # Reportes y gráficos
│   ├── viewmodel/
│   │   ├── TransaccionViewModel.kt   # VM transacciones
│   │   └── CategoriaViewModel.kt     # VM categorías
│   └── theme/
│       ├── Color.kt                  # Colores del tema
│       ├── Theme.kt                  # Configuración tema
│       └── Type.kt                   # Tipografía
└── MainActivity.kt                   # Actividad principal
```

## 🚀 Instalación y Configuración

### Prerrequisitos
- Android Studio Hedgehog | 2023.1.1 o superior
- JDK 17 o superior
- Android SDK 34
- Dispositivo/Emulador con Android 7.0 (API 24) o superior

### Pasos de Instalación

1. **Clonar el repositorio**
   ```bash
   git clone https://github.com/tu-usuario/mi-balance.git
   cd mi-balance
   ```

2. **Abrir en Android Studio**
   - Abrir Android Studio
   - File → Open → Seleccionar la carpeta del proyecto

3. **Sincronizar dependencias**
   - Hacer clic en "Sync Now" cuando aparezca la notificación
   - O ejecutar: File → Sync Project with Gradle Files

4. **Compilar y ejecutar**
   - Conectar dispositivo Android o iniciar emulador
   - Presionar el botón "Run" (▶️) en Android Studio

## 📋 Dependencias Principales

```kotlin
dependencies {
    // Compose BOM
    implementation(platform("androidx.compose:compose-bom:2024.09.00"))
    
    // Compose Core
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui-tooling-preview")
    
    // Navigation
    implementation("androidx.navigation:navigation-compose:2.8.4")
    
    // ViewModel
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    
    // Room Database
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")
    
    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.8.1")
    
    // Material Icons Extended
    implementation("androidx.compose.material:material-icons-extended:1.5.4")
}
```

## 💾 Base de Datos

### Esquema de Base de Datos

#### Tabla: transacciones
```sql
CREATE TABLE transacciones (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    monto REAL NOT NULL,
    tipo TEXT NOT NULL,          -- 'INGRESO' o 'GASTO'
    categoria TEXT NOT NULL,
    descripcion TEXT,
    fecha INTEGER NOT NULL       -- timestamp en milisegundos
);
```

#### Tabla: categorias
```sql
CREATE TABLE categorias (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre TEXT NOT NULL,
    tipo TEXT NOT NULL,          -- 'INGRESO' o 'GASTO'
    icono TEXT,                  -- Para futuras funcionalidades
    color TEXT                   -- Para futuras funcionalidades
);
```

### Categorías por Defecto

#### Ingresos
- Salario
- Freelance
- Inversiones
- Otros Ingresos

#### Gastos
- Comida
- Transporte
- Entretenimiento
- Compras
- Salud
- Educación
- Servicios
- Otros Gastos

## 🎯 Características Detalladas

### Dashboard Principal
- **Cards de Resumen**: Saldo total, ingresos y gastos con colores distintivos
- **Lista de Transacciones**: Muestra las transacciones más recientes
- **Acciones Rápidas**: Botones para editar y eliminar transacciones
- **Estado Vacío**: Mensaje amigable cuando no hay transacciones

### Formulario de Transacciones
- **Validación en Tiempo Real**: Campos obligatorios y formateo de montos
- **Selector de Tipo**: Radio buttons para Ingreso/Gasto
- **Dropdown Dinámico**: Categorías filtradas por tipo seleccionado
- **DatePicker Nativo**: Selector de fecha integrado del sistema
- **Modo Edición**: Carga automática de datos existentes

### Gestión de Categorías
- **CRUD Completo**: Crear, leer, actualizar y eliminar categorías
- **Filtros por Tipo**: Tabs para ver todas, ingresos o gastos
- **Validaciones**: Nombres únicos y longitud mínima
- **Confirmación de Eliminación**: Dialog de seguridad

### Reportes y Estadísticas
- **Gráfico de Barras**: Implementado con Canvas nativo de Compose
- **Distribución por Categoría**: Visualización de gastos por categoría
- **Estadísticas Detalladas**: Porcentajes y montos por categoría
- **Estado Vacío**: Mensaje cuando no hay datos para mostrar

### Navegación
- **Bottom Navigation**: 4 tabs principales estilo Instagram
- **Navegación Fluida**: Transiciones suaves entre pantallas
- **Estado Preservado**: Mantiene el estado al cambiar de tab
- **Deep Linking**: Soporte para navegación directa a pantallas específicas

## 🔧 Configuración de Desarrollo

### Gradle Configuration

```kotlin
android {
    compileSdk = 34
    
    defaultConfig {
        minSdk = 24
        targetSdk = 34
    }
    
    buildFeatures {
        compose = true
    }
    
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
}
```

### Plugins Requeridos
```kotlin
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
}
```

## 🧪 Testing

### Estructura de Tests
```
app/src/
├── test/                          # Unit Tests
├── androidTest/                   # Integration Tests
└── main/
```

### Ejecución de Tests
```bash
# Unit tests
./gradlew test

# Android tests
./gradlew connectedAndroidTest

# Todos los tests
./gradlew check
```

## 🔄 Flujo de Datos

### Arquitectura MVVM
```
View (Compose) ↔ ViewModel ↔ Repository ↔ DAO ↔ Room Database
```

### Estado Reactivo
```kotlin
// ViewModel expone StateFlow
val transacciones: StateFlow<List<Transaccion>>

// UI observa cambios
val transacciones by viewModel.transacciones.collectAsState()
```

## 📝 Ejemplos de Uso

### Agregar Transacción
```kotlin
// Crear nueva transacción
val transaccion = Transaccion(
    monto = 50.00,
    tipo = TipoTransaccion.GASTO,
    categoria = "Comida",
    descripcion = "Almuerzo",
    fecha = System.currentTimeMillis()
)

// Guardar en base de datos
viewModel.agregarTransaccion(transaccion)
```

### Crear Categoría
```kotlin
// Nueva categoría personalizada
val categoria = Categoria(
    nombre = "Gimnasio",
    tipo = TipoTransaccion.GASTO
)

// Guardar en base de datos
categoriaViewModel.agregarCategoria(categoria)
```

## 🚦 Estados de la Aplicación

### Estados de Carga
- **Loading**: Indicadores de progreso durante operaciones
- **Success**: Datos cargados correctamente
- **Error**: Manejo de errores con mensajes informativos
- **Empty**: Estados vacíos con acciones sugeridas
