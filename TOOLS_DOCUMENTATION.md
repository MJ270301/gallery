# Google AI Edge Gallery - Developer Tools Documentation

This document provides comprehensive documentation for the utility tools and helpers integrated into the Google AI Edge Gallery app.

## Table of Contents

1. [Performance Monitoring](#performance-monitoring)
2. [Text Processing](#text-processing)
3. [Cache Management](#cache-management)
4. [Validation Utilities](#validation-utilities)
5. [Network Utilities](#network-utilities)
6. [File Utilities](#file-utilities)
7. [Animation Utilities](#animation-utilities)
8. [Benchmark Utilities](#benchmark-utilities)
9. [Debug Utilities](#debug-utilities)
10. [String Extensions](#string-extensions)

---

## Performance Monitoring

**Location:** `com.google.ai.edge.gallery.common.PerformanceMonitor`

### Overview
Monitor and track operation performance throughout your app with automatic metrics collection and statistics.

### Features
- Measure operation duration with suspend and synchronous variants
- Track metrics with metadata
- Calculate statistics (average, min, max, standard deviation)
- Limited history to prevent memory bloat

### Usage

```kotlin
// Measure a suspend operation
val result = PerformanceMonitor.measureOperation(
    operationName = "model_initialization",
    metadata = mapOf("modelId" to "gemma-2b")
) {
    initializeModel()
}

// Measure a synchronous operation
val data = PerformanceMonitor.measureOperationSync(
    operationName = "data_parsing"
) {
    parseData()
}

// Get statistics for an operation
val stats = PerformanceMonitor.getStatistics("model_initialization")
println("Average duration: ${stats?.averageMs}ms")

// Clear all metrics
PerformanceMonitor.clearMetrics()
```

---

## Text Processing

**Location:** `com.google.ai.edge.gallery.common.TextProcessingUtils`

### Overview
Comprehensive text processing utilities for handling LLM responses, user input, and content manipulation.

### Features
- Sanitize and validate input
- Extract code blocks and URLs
- Count words and estimate tokens
- Split text into chunks
- Remove markdown formatting
- Calculate reading time

### Usage

```kotlin
// Sanitize user input
val clean = TextProcessingUtils.sanitizeInput(userInput, maxLength = 5000)

// Extract code blocks
val codeBlocks = TextProcessingUtils.extractCodeBlocks(llmResponse)
codeBlocks.forEach { block ->
    println("Language: ${block.language}")
    println("Code: ${block.code}")
}

// Estimate tokens
val tokenCount = TextProcessingUtils.estimateTokens(prompt)

// Split into chunks
val chunks = TextProcessingUtils.splitIntoChunks(longText, maxChunkSize = 1000)

// Validate prompt
val isValid = TextProcessingUtils.isValidPrompt(text, minLength = 5, maxLength = 10000)
```

---

## Cache Management

**Location:** `com.google.ai.edge.gallery.common.CacheManager`

### Overview
Manage in-memory and disk cache with expiry support and size limits.

### Features
- In-memory caching with automatic eviction
- Cache expiry support
- Disk cache size calculation
- Cache statistics

### Usage

```kotlin
val cacheManager = CacheManager(context)

// Put with expiry
cacheManager.put("user_preferences", preferences, expiryMs = 3600000) // 1 hour

// Get from cache
val prefs = cacheManager.get<UserPreferences>("user_preferences")

// Clear expired entries
cacheManager.clearExpiredCache()

// Get cache size
val size = cacheManager.getCacheSize()

// Get statistics
val stats = cacheManager.getCacheStatistics()
println("Total entries: ${stats.totalEntries}")
println("Expired entries: ${stats.expiredEntries}")
```

---

## Validation Utilities

**Location:** `com.google.ai.edge.gallery.common.ValidationUtils`

### Overview
Validate model files, images, audio, URLs, and configuration parameters.

### Features
- Model file validation
- Image and audio URI validation
- URL validation
- Model configuration validation
- Model ID sanitization

### Usage

```kotlin
// Validate model file
val result = ValidationUtils.isValidModelFile(filePath)
if (result.isValid) {
    println("Valid: ${result.message}")
} else {
    println("Invalid: ${result.message}")
}

// Validate image
val imageResult = ValidationUtils.isValidImageUri(uri, context)

// Validate model config
val configResult = ValidationUtils.validateModelConfig(
    temperature = 0.7f,
    topK = 40,
    topP = 0.9f,
    maxTokens = 2048
)

// Sanitize model ID
val cleanId = ValidationUtils.sanitizeModelId("My Model Name!")
// Result: "My_Model_Name"
```

---

## Network Utilities

**Location:** `com.google.ai.edge.gallery.common.NetworkUtils`

### Overview
Monitor network connectivity and implement retry policies for network operations.

### Features
- Real-time network state monitoring
- Connection type detection (WiFi, Cellular, etc.)
- Metered connection detection
- Exponential backoff retry policy
- Conditional retry logic

### Usage

```kotlin
// Monitor network state
val networkMonitor = NetworkMonitor(context)
networkMonitor.startMonitoring()

lifecycleScope.launch {
    networkMonitor.networkState.collect { state ->
        when (state) {
            NetworkState.AVAILABLE -> println("Network available")
            NetworkState.UNAVAILABLE -> println("Network unavailable")
            NetworkState.METERED -> println("Metered connection")
        }
    }
}

// Check connection type
val connectionType = networkMonitor.getConnectionType()
val isWifi = networkMonitor.isWifiConnected()

// Retry with exponential backoff
val result = RetryPolicy.retry(
    maxAttempts = 3,
    initialDelayMs = 1000,
    factor = 2.0
) {
    downloadModel()
}

result.onSuccess { data ->
    println("Success: $data")
}.onFailure { error ->
    println("Failed after retries: ${error.message}")
}

// Stop monitoring
networkMonitor.stopMonitoring()
```

---

## File Utilities

**Location:** `com.google.ai.edge.gallery.common.FileUtils`

### Overview
Comprehensive file operations including copying, moving, checksums, and zip extraction.

### Features
- File copying and moving
- Checksum calculation and verification
- Zip file extraction with progress
- Directory size calculation
- MIME type detection

### Usage

```kotlin
// Copy file
val success = FileUtils.copyFile(sourceFile, destinationFile)

// Calculate checksum
val checksum = FileUtils.calculateChecksum(file, algorithm = "SHA-256")

// Verify checksum
val isValid = FileUtils.verifyChecksum(file, expectedChecksum)

// Extract zip with progress
FileUtils.extractZip(
    zipFile = zipFile,
    destinationDir = extractDir,
    onProgress = { filesExtracted ->
        println("Extracted $filesExtracted files")
    }
)

// Get directory size
val size = FileUtils.getDirectorySize(directory)

// Copy URI to file
FileUtils.copyUriToFile(context, imageUri, destinationFile)

// List files by extension
val tfliteFiles = FileUtils.listFiles(directory, extension = "tflite")
```

---

## Animation Utilities

**Location:** `com.google.ai.edge.gallery.ui.common.AnimationUtils`

### Overview
Ready-to-use animation composables for common UI patterns.

### Features
- Fade, slide, expand, and scale animations
- Bounce and shake effects
- Pulse and rotate animations
- Customizable duration and easing

### Usage

```kotlin
// Fade in animation
FadeInAnimation(visible = isVisible) {
    Text("Hello World")
}

// Slide from left
SlideInFromLeftAnimation(visible = showContent, durationMs = 400) {
    ContentView()
}

// Scale with bounce
BouncyScaleAnimation(visible = showDialog) {
    Dialog()
}

// Pulse effect
PulseAnimation(minScale = 0.95f, maxScale = 1.05f) { scale ->
    Box(modifier = Modifier.scale(scale)) {
        Icon(Icons.Default.Favorite, contentDescription = null)
    }
}

// Shake animation
ShakeAnimation(
    enabled = shouldShake,
    onAnimationEnd = { shouldShake = false }
) { offsetX ->
    TextField(
        value = text,
        onValueChange = { text = it },
        modifier = Modifier.offset(x = offsetX.dp)
    )
}
```

---

## Benchmark Utilities

**Location:** `com.google.ai.edge.gallery.common.BenchmarkUtils`

### Overview
Track and compare model performance across multiple runs.

### Features
- Store benchmark results
- Calculate statistics (average, min, max, std dev)
- Compare models side-by-side
- Export results to CSV
- Performance grading system

### Usage

```kotlin
// Add benchmark result
val result = BenchmarkResult(
    modelId = "gemma-2b",
    taskType = "chat",
    ttftMs = 523,
    decodeSpeedTokensPerSecond = 45.2f,
    totalDurationMs = 2100,
    tokensGenerated = 75
)
BenchmarkUtils.addResult(result)

// Get statistics
val stats = BenchmarkUtils.getStatistics("gemma-2b", "chat")
println("Average TTFT: ${stats?.avgTtftMs}ms")
println("Runs: ${stats?.runCount}")

// Compare models
val comparison = BenchmarkUtils.compareModels("gemma-2b", "phi-3")
comparison?.let {
    println("TTFT difference: ${it.ttftDifferenceMs}ms")
    println("${it.ttftPercentageFaster}% faster")
}

// Get performance grade
stats?.let {
    val grade = BenchmarkUtils.getPerformanceGrade(it)
    println("Rating: ${grade.rating}")
    println("Overall grade: ${grade.overallGrade}/5")
}

// Export results
val csv = BenchmarkUtils.exportResults(modelId = "gemma-2b")
```

---

## Debug Utilities

**Location:** `com.google.ai.edge.gallery.common.DebugUtils`

### Overview
Enhanced debugging and logging capabilities with history tracking and export.

### Features
- Debug mode toggle
- Log history with levels
- Export logs to file
- Device and memory information
- Debug report generation

### Usage

```kotlin
// Enable debug mode
DebugUtils.setDebugMode(true)

// Log with different levels
DebugUtils.logDebug("MyTag", "Debug message")
DebugUtils.logInfo("MyTag", "Info message")
DebugUtils.logError("MyTag", "Error occurred", exception)

// Get log history
val recentLogs = DebugUtils.getLogHistory(
    level = DebugUtils.LogLevel.ERROR,
    limit = 50
)

// Export logs
val logFile = DebugUtils.exportLogs(context)

// Get device info
val deviceInfo = DebugUtils.getDeviceInfo()
println("Device: ${deviceInfo.manufacturer} ${deviceInfo.model}")

// Log memory info
DebugUtils.logMemoryInfo(context)

// Measure operation time
val result = DebugUtils.measureTime("MyTag", "Data processing") {
    processData()
}

// Create debug report
val report = DebugUtils.createDebugReport(context)
```

---

## String Extensions

**Location:** `com.google.ai.edge.gallery.common.StringExtensions`

### Overview
Kotlin extension functions for common string operations.

### Features
- Case conversions (title, camel, snake, kebab)
- Email validation and masking
- Truncation and wrapping
- Base64 encoding/decoding
- Number extraction

### Usage

```kotlin
// Case conversions
"hello world".toTitleCase() // "Hello World"
"hello world".toCamelCase() // "helloWorld"
"HelloWorld".toSnakeCase() // "hello_world"
"hello_world".toKebabCase() // "hello-world"

// Email operations
"user@example.com".isValidEmail() // true
"john.doe@example.com".maskEmail() // "jo*******@example.com"

// Truncate and ellipsize
"Long text here".truncate(10) // "Long te..."
"Very long text".ellipsize(15, EllipsisPosition.MIDDLE) // "Very l...text"

// Validation
"abc123".isAlphanumeric() // true
"12345".isNumeric() // true

// Extract numbers
"Price is 100 dollars and 50 cents".extractNumbers() // [100, 50]

// Word wrapping
val lines = "This is a long sentence".wrap(width = 10)

// Multiple replacements
val result = "Hello {name}, welcome to {place}".replaceMultiple(
    mapOf("{name}" to "John", "{place}" to "Gallery")
)
```

---

## Integration Examples

### Example 1: Model Download with Progress and Retry

```kotlin
class ModelDownloader(
    private val context: Context,
    private val networkMonitor: NetworkMonitor,
    private val cacheManager: CacheManager
) {
    suspend fun downloadModel(modelUrl: String, modelId: String): Result<File> {
        // Check network
        if (!networkMonitor.isNetworkAvailable()) {
            return Result.failure(Exception("No network available"))
        }

        // Warn on metered connection
        if (networkMonitor.isMeteredConnection()) {
            DebugUtils.logWarn("ModelDownloader", "Downloading on metered connection")
        }

        // Validate URL
        val validation = ValidationUtils.isValidUrl(modelUrl)
        if (!validation.isValid) {
            return Result.failure(Exception(validation.message))
        }

        // Download with retry and performance monitoring
        return PerformanceMonitor.measureOperation(
            operationName = "model_download",
            metadata = mapOf("modelId" to modelId)
        ) {
            RetryPolicy.retry(
                maxAttempts = 3,
                initialDelayMs = 2000
            ) {
                performDownload(modelUrl, modelId)
            }
        }
    }

    private suspend fun performDownload(url: String, modelId: String): File {
        // Implementation
        TODO()
    }
}
```

### Example 2: Enhanced Chat UI with Animations

```kotlin
@Composable
fun ChatMessage(
    message: Message,
    isVisible: Boolean
) {
    SlideInFromLeftAnimation(visible = isVisible) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Process and display text
                val processedText = TextProcessingUtils.removeMarkdownFormatting(message.text)
                Text(processedText)

                // Show code blocks if any
                val codeBlocks = TextProcessingUtils.extractCodeBlocks(message.text)
                codeBlocks.forEach { block ->
                    CodeBlockView(block)
                }

                // Show reading time
                val readingTime = TextProcessingUtils.calculateReadingTime(message.text)
                Text(
                    text = "$readingTime min read",
                    style = MaterialTheme.typography.caption
                )
            }
        }
    }
}
```

### Example 3: Comprehensive Error Handling

```kotlin
class ModelInitializer(private val context: Context) {
    suspend fun initializeModel(modelPath: String): Result<Model> {
        // Validate file
        val validation = ValidationUtils.isValidModelFile(modelPath)
        if (!validation.isValid) {
            DebugUtils.logError("ModelInit", "Invalid model file: ${validation.message}")
            return Result.failure(Exception(validation.message))
        }

        // Check memory
        val memInfo = DebugUtils.getMemoryInfo(context)
        if (memInfo.isLowMemory) {
            DebugUtils.logWarn("ModelInit", "Low memory warning")
        }

        // Initialize with performance tracking
        return try {
            PerformanceMonitor.measureOperation(
                operationName = "model_initialization",
                metadata = mapOf("modelPath" to modelPath)
            ) {
                // Actual initialization
                val model = loadModel(modelPath)
                
                // Record benchmark
                val benchmark = BenchmarkResult(
                    modelId = model.id,
                    taskType = "initialization",
                    ttftMs = 0,
                    decodeSpeedTokensPerSecond = 0f,
                    totalDurationMs = System.currentTimeMillis()
                )
                BenchmarkUtils.addResult(benchmark)
                
                Result.success(model)
            }
        } catch (e: Exception) {
            DebugUtils.logError("ModelInit", "Failed to initialize model", e)
            Result.failure(e)
        }
    }
}
```

---

## Best Practices

1. **Performance Monitoring**: Use it for operations that might be slow (model loading, inference, file I/O)
2. **Caching**: Cache expensive computations and network responses
3. **Validation**: Always validate user input and file paths before processing
4. **Network**: Check network state before starting downloads
5. **Debugging**: Enable debug mode during development, disable in production
6. **Benchmarking**: Track metrics over time to identify performance regressions
7. **Animations**: Use animations sparingly for important state changes
8. **Error Handling**: Log errors with DebugUtils for better troubleshooting

---

## Contributing

When adding new utility functions:
1. Follow existing patterns and naming conventions
2. Add comprehensive documentation
3. Include usage examples
4. Write unit tests
5. Update this documentation file

---

## License

Copyright 2025 Google LLC. Licensed under the Apache License, Version 2.0.
