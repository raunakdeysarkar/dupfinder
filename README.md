# DupFinder

A lightweight Java command-line tool that scans directories recursively to detect exact duplicate files using byte-size filtering and SHA-256 cryptographic hashing.

## How It Works

Hashing every file on a drive is slow, so `DupFinder` uses a two-stage pipeline to avoid unnecessary disk reads:

1. **Size Grouping (`java.nio.file`)**: Recursively walks the target directory and groups regular files by their exact byte size. Any file with a unique size cannot have a duplicate and is immediately skipped.
2. **SHA-256 Verification (`java.security.MessageDigest`)**: Computes a SHA-256 hash only for files that share an identical byte size, grouping files with matching digests as confirmed duplicates.

### What is SHA-256?

**SHA-256** (Secure Hash Algorithm 256-bit) is a cryptographic hash function that acts like a digital fingerprint for data. It reads the raw bytes of any file—regardless of size or filename—and produces a fixed **64-character hexadecimal string**.

* **Deterministic:** Two files with identical contents will always generate the exact same 64-character hash, even if they have different names or live in different folders.
* **Avalanche Effect:** Changing even a single character, bit, or whitespace inside a file completely alters the resulting hash, eliminating false positives between files that merely happen to share the same byte size.

## Prerequisites

* **Java 17 or higher** (uses `java.util.HexFormat` and `java.nio.file.Path.of`)

## Usage

1. **Clone the repository:**
   ```bash
   git clone [https://github.com/raunakdeysarkar/dupfinder.git](https://github.com/raunakdeysarkar/dupfinder.git)
   cd dupfinder
   ```

2. **Compile the source file:**
   ```bash
   javac DupFinder.java
   ```

3. **Run against a directory:**
   ```bash
   java DupFinder /path/to/target_folder
   ```
   *(If no path argument is provided, `DupFinder` defaults to scanning the current directory `.`.)*

## Example Output

```text
Duplicate files (340f0aa513ba89050fa47081ff8dd24354fb9ce31339b0b3535d0f4fd70a6416): [./test_dir/b.txt, ./test_dir/a.txt]
```
## Running with Docker (No Local Java Required)

If you do not have Java 17+ installed locally, you can build and run `DupFinder` inside a lightweight Docker container.

1. **Build the Docker image:**

   ```bash
   docker build -t dupfinder .
   ```

2. **Run against a directory (mounted read-only for safety):**

   ```bash
   docker run --rm -v /path/to/target_folder:/scan:ro dupfinder /scan
   ```
