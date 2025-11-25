# API Documentation

## Overview

Google AI Edge Gallery provides several APIs for extending functionality and integrating with external systems.

## Custom Task API

### Interface Definition

```kotlin
interface CustomTask {
    fun getName(): String
    fun getDescription(): String
    fun getIcon(): ImageVector
    fun isAvailable(): Boolean
    suspend fun execute(input: TaskInput): TaskOutput
    fun getConfigScreen(): @Composable () -> Unit
}
```

### Creating a Custom Task

1. **Implement the interface**

```kotlin
@Singleton
class MyCustomTask @Inject constructor() : CustomTask {
    override fun getName(): String = "My Custom Task"
    
    override fun getDescription(): String = "Description of what this task does"
    
    override fun getIcon(): ImageVector = Icons.Default.Star
    
    override fun isAvailable(): Boolean = true
    
    override suspend fun execute(input: TaskInput): TaskOutput {
        // Your custom AI logic here
        return TaskOutput.Success(result = "Task completed successfully")
    }
    
    override fun getConfigScreen(): @Composable () -> Unit = {
        // Your configuration UI here
        MyTaskConfigScreen()
    }
}
```

2. **Register with Hilt**

```kotlin
@Module
@InstallIn(SingletonComponent::class)
abstract class CustomTaskModule {
    @Binds
    @IntoSet
    abstract fun bindMyCustomTask(
        myCustomTask: MyCustomTask
    ): CustomTask
}
```

## Data Layer APIs

### DownloadRepository

Manages model downloads and updates.

```kotlin
interface DownloadRepository {
    suspend fun downloadModel(modelUrl: String, progressCallback: (Float) -> Unit)
    suspend fun deleteModel(modelId: String)
    suspend fun getDownloadedModels(): List<ModelInfo>
    fun getDownloadProgress(modelId: String): Flow<Float>
}
```

### DataStoreRepository

Handles app settings and user preferences.

```kotlin
interface DataStoreRepository {
    suspend fun saveUserPreferences(preferences: UserPreferences)
    suspend fun getUserPreferences(): UserPreferences
    suspend fun saveModelSettings(settings: ModelSettings)
    suspend fun getModelSettings(): ModelSettings
}
```

## Model Management APIs

### ModelManagerViewModel

Central view model for managing AI models.

```kotlin
class ModelManagerViewModel @Inject constructor(
    private val downloadRepository: DownloadRepository,
    private val dataStoreRepository: DataStoreRepository
) : ViewModel() {
    
    val availableModels: StateFlow<List<ModelInfo>>
    val downloadedModels: StateFlow<List<ModelInfo>>
    val downloadProgress: StateFlow<Map<String, Float>>
    
    suspend fun downloadModel(modelId: String)
    suspend fun deleteModel(modelId: String)
    suspend fun setActiveModel(modelId: String)
}
```

## OAuth Integration

### HuggingFace OAuth

The app integrates with HuggingFace for model authentication.

```kotlin
object ProjectConfig {
    const val clientId: String
    const val redirectUri: String
    val authServiceConfig: AuthorizationServiceConfiguration
}
```

## UI Components

### Common Components

- **ClickableLink**: Clickable text links
- **ModelCard**: Model information display
- **ProgressIndicator**: Download progress
- **ErrorDialog**: Error handling UI

### Navigation

```kotlin
@Composable
fun GalleryNavGraph(
    navController: NavHostController,
    startDestination: String = "home"
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable("home") { HomeScreen() }
        composable("chat") { LlmChatScreen() }
        composable("models") { ModelManagerScreen() }
        // Add more routes as needed
    }
}
```

## Error Handling

### Standard Error Types

```kotlin
sealed class GalleryError : Exception() {
    object NetworkError : GalleryError()
    object ModelDownloadError : GalleryError()
    object ModelInitializationError : GalleryError()
    object AuthenticationError : GalleryError()
    data class ValidationError(val message: String) : GalleryError()
}
```

## Performance Monitoring

### Benchmarking

The app includes built-in performance monitoring:

```kotlin
data class PerformanceMetrics(
    val timeToFirstToken: Long,
    val tokensPerSecond: Float,
    val totalLatency: Long,
    val memoryUsage: Long
)
```

## Security Considerations

### Model Validation

All downloaded models are validated before use:

```kotlin
interface ModelValidator {
    suspend fun validateModel(modelPath: String): ValidationResult
}

sealed class ValidationResult {
    object Valid : ValidationResult()
    data class Invalid(val reason: String) : ValidationResult()
    object Corrupted : ValidationResult()
}
```

## Testing APIs

### Test Utilities

```kotlin
@ExperimentalCoroutinesApi
class MainDispatcherRule : TestWatcher() {
    private val testDispatcher = StandardTestDispatcher()
    
    override fun starting(description: Description) {
        Dispatchers.setMain(testDispatcher)
    }
    
    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}
```

## Contributing to APIs

When extending the APIs:

1. Follow existing patterns and conventions
2. Add comprehensive documentation
3. Include unit tests
4. Consider backward compatibility
5. Update relevant model classes

For more detailed examples, see the `ExampleCustomTask` implementation in the source code.