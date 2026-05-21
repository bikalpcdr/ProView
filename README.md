# ProView

ProView is a Modern Image Viewer Application built with JavaFX and Java 17.

## Features
- **JavaFX-based UI**: Modern and responsive user interface built using JavaFX 21.
- **Extended Format Support**: Supports common formats like JPEG and BMP, as well as modern formats like WebP, powered by TwelveMonkeys ImageIO.
- **Metadata Extraction**: View image EXIF and metadata information seamlessly using `metadata-extractor`.

## Requirements
- Java 17 or higher
- Maven 3.6+

## Getting Started

### Build the project

You can build the project using the included Maven wrapper:

```bash
./mvnw clean install
```

### Run the application

To run the application locally:

```bash
./mvnw javafx:run
```

## Dependencies
- [JavaFX 21](https://openjfx.io/) - UI framework
- [TwelveMonkeys ImageIO](https://github.com/haraldk/TwelveMonkeys) - Extended image format support (WebP, BMP, JPEG)
- [Metadata Extractor](https://github.com/drewnoakes/metadata-extractor) - Exif and metadata extraction
- [SLF4J](https://www.slf4j.org/) - Simple logging facade for Java
