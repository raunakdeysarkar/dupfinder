cat << 'EOF' > README.md

# DupFinder



A lightweight Java command-line tool that scans directories recursively to detect exact duplicate files using byte-size filtering and SHA-256 cryptographic hashing.



## How It Works



Hashing every file on a drive is slow, so `DupFinder` uses a two-stage pipeline to avoid unnecessary disk reads:



1\. \*\*Size Grouping (`java.nio.file`)\*\*: Recursively walks the target directory and groups regular files by their exact byte size. Any file with a unique size cannot have a duplicate and is immediately skipped.

2\. \*\*SHA-256 Verification (`java.security.MessageDigest`)\*\*: Computes a SHA-256 hash only for files that share an identical byte size, grouping files with matching digests as confirmed duplicates.



### What is SHA-256?



\*\*SHA-256\*\* (Secure Hash Algorithm 256-bit) is a cryptographic hash function that acts like a digital fingerprint for data. It reads the raw bytes of any file—regardless of size or filename—and produces a fixed \*\*64-character hexadecimal string\*\*.



\- \*\*Deterministic:\*\* Two files with identical contents will generate the exact same 64-character hash, even if they have different names or live in different folders.

\- \*\*Avalanche Effect:\*\* Changing even a single character, bit, or whitespace inside a file alters the resulting hash, avoiding false positives between files that merely happen to share the same byte size.



## Prerequisites



\- \*\*Java 17 or higher\*\* (uses `java.util.HexFormat` and `java.nio.file.Path.of`)

\- \*\*Docker\*\* \*(optional, for containerized execution)\*



## Usage



1\. \*\*Clone the repository:\*\*

&#x20;  ```bash

&#x20;  git clone \[https://github.com/raunakdeysarkar/dupfinder.git](https://github.com/raunakdeysarkar/dupfinder.git)

&#x20;  cd dupfinder

&#x20;  ```



2\. \*\*Compile the source file:\*\*

&#x20;  ```bash

&#x20;  javac DupFinder.java

&#x20;  ```



3\. \*\*Run against a directory:\*\*

&#x20;  ```bash

&#x20;  java DupFinder /path/to/target\_folder

&#x20;  ```

&#x20;  \*(If no path argument is provided, `DupFinder` defaults to scanning the current directory `.`.)\*



## Running with Docker



Packaged as a lightweight \*\*76.7 MB\*\* multi-stage Alpine Linux image (`eclipse-temurin:21-jre-alpine`):



```bash

docker build -t dupfinder .

docker run --rm -v /path/to/target\_folder:/data dupfinder /data

```



## Performance Benchmark



Tested on a synthetic directory of \*\*10,000 files (\~50 MB total)\*\* containing 9,990 unique-size files and 11 duplicates:



| Metric | Result |

| :--- | :--- |

| \*\*Total Files Scanned\*\* | 10,000 files |

| \*\*Execution Time\*\* | \*\*0.589 seconds\*\* |

| \*\*SHA-256 Hashes Skipped\*\* | \*\*99.89%\*\* (9,989 of 10,000 files filtered out by byte size) |



## Running Tests



Automated edge-case tests (`DupFinderTest.java`) use \*\*JUnit 5\*\* to verify duplicate detection, 0-byte empty files, same-byte-size collisions, and symlink cycle safety:



```bash

javac -cp .:lib/junit-platform-console-standalone.jar DupFinderTest.java

java -jar lib/junit-platform-console-standalone.jar execute -cp . --scan-class-path

```



## Example Output



```text

Duplicate files (340f0aa513ba89050fa47081ff8dd24354fb9ce31339b0b3535d0f4fd70a6416): \[./test\_dir/b.txt, ./test\_dir/a.txt]

```

EOF

git add README.md \&\& git commit -m "Fix README formatting" \&\& git push origin main

