# Contributing to Google AI Edge Gallery

We welcome contributions to the Google AI Edge Gallery! This document provides guidelines for contributors.

## 🤝 How to Contribute

### Reporting Issues

- **Bug Reports**: Use our [bug report template](https://github.com/google-ai-edge/gallery/issues/new?assignees=&labels=bug&template=bug_report.md&title=%5BBUG%5D)
- **Feature Requests**: Use our [feature request template](https://github.com/google-ai-edge/gallery/issues/new?assignees=&labels=enhancement&template=feature_request.md&title=%5BFEATURE%5D)
- **Security Issues**: Please report privately to security@google.com (see [SECURITY.md](SECURITY.md))

### Development Setup

1. **Fork the repository**
   ```bash
   git clone https://github.com/your-username/gallery.git
   cd gallery
   ```

2. **Set up your HuggingFace OAuth credentials**
   - Create a HuggingFace Developer Application
   - Update `ProjectConfig.kt` with your credentials
   - Update `build.gradle.kts` with your redirect scheme

3. **Build the app**
   ```bash
   cd Android/src
   ./gradlew assembleDebug
   ```

### Submitting Changes

1. **Create a feature branch**
   ```bash
   git checkout -b feature/your-feature-name
   ```

2. **Make your changes**
   - Follow existing code style and conventions
   - Add tests for new functionality
   - Update documentation as needed

3. **Test your changes**
   ```bash
   ./gradlew test
   ./gradlew assembleDebug
   ```

4. **Commit your changes**
   ```bash
   git add .
   git commit -m "feat: add your feature description"
   ```

5. **Push and create a Pull Request**
   ```bash
   git push origin feature/your-feature-name
   ```

## 📝 Code Style Guidelines

### Kotlin/Android

- Follow [Kotlin coding conventions](https://kotlinlang.org/docs/coding-conventions.html)
- Use meaningful variable and function names
- Add KDoc comments for public APIs
- Use Jetpack Compose for UI components

### Example Code Structure

```kotlin
/**
 * Brief description of what this class does.
 *
 * @property propertyName Description of the property
 */
class ExampleClass(
    private val dependency: DependencyType
) {
    /**
     * Brief description of what this function does.
     *
     * @param paramName Description of parameter
     * @return Description of return value
     */
    fun exampleFunction(paramName: String): ReturnType {
        // Implementation
    }
}
```

## 🧪 Testing

- Write unit tests for new functionality
- Test UI components where applicable
- Ensure all tests pass before submitting PR
- Aim for good test coverage

## 📖 Documentation

- Update README.md for user-facing changes
- Update DEVELOPMENT.md for build/development changes
- Add inline code comments for complex logic
- Consider adding examples for new features

## 🏗️ Architecture Guidelines

### Custom Tasks

The app supports custom AI tasks through the `customtasks` package:

1. **Create a custom task implementation**
   ```kotlin
   @Singleton
   class MyCustomTask @Inject constructor() : CustomTask {
       override fun getName(): String = "My Custom Task"
       override fun getDescription(): String = "Description of what it does"
       // Implement other required methods
   }
   ```

2. **Add Hilt multibinding**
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

### Model Integration

When adding new model support:
1. Update model allowlist JSON files
2. Ensure proper error handling
3. Add appropriate UI feedback
4. Test download and initialization

## 🚀 Release Process

Releases are automated through GitHub Actions:

1. **Main branch** → Automatic release creation
2. **Pull requests** → Build verification only
3. **Manual workflow dispatch** → On-demand builds

## 📋 Pull Request Checklist

Before submitting a PR, ensure:

- [ ] Code follows project style guidelines
- [ ] All tests pass
- [ ] Documentation is updated
- [ ] Build succeeds on all targets
- [ ] No breaking changes (or clearly documented)
- [ ] Security considerations addressed
- [ ] Performance impact considered

## 🎯 Areas for Contribution

We particularly welcome contributions in:

- **New AI Tasks**: Implement additional AI capabilities
- **UI/UX Improvements**: Enhance user experience
- **Performance Optimizations**: Improve app performance
- **Documentation**: Improve guides and examples
- **Testing**: Add more comprehensive test coverage
- **Model Support**: Add support for new model formats

## 📞 Getting Help

- **GitHub Issues**: For bugs and feature requests
- **GitHub Discussions**: For general questions and ideas
- **Development Wiki**: For detailed guides

## 📄 License

By contributing, you agree that your contributions will be licensed under the same license as the project (Apache License 2.0).

---

Thank you for contributing to Google AI Edge Gallery! 🎉