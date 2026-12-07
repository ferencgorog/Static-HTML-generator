# Static-HTML-generator
# Static Image Gallery HTML Generator (Java)

An object-oriented Java application that recursively traverses a target directory passed via command-line argument, generates an individual navigation `.html` page for each supported image, and creates an `index.html` file in every directory using relative links.

## Key Features

* **Input Validation:** Prints an error message and exits if the directory argument is missing, the path does not exist, or a file is provided instead of a directory.
* **Recursive Directory Traversal:** Visits all subdirectories (including empty folders and deeper nesting levels) while logging each processed directory.
* **Filtering and Sorting:** Processes only lowercase `.jpg`, `.png`, and `.jpeg` files; ignores uppercase extensions (such as `.JPG`) and other files (such as `.txt`), and sorts entries by name (`FileNameComparator`).
* **Relative HTML Navigation:**
  * `index.html`: Includes a `Start Page` link to the root `index.html`, a `<<` (`../index.html`) link to the parent directory when inside a subdirectory, a list of subdirectories, and a list of images.
  * `<image_name>.html`: Includes `Start Page`, `^^` (`index.html` in the current directory), `<<` (previous image, `#` on the first image), `>>` (next image, `#` on the last image), and clicking the image advances to the next image (`#` on the last image).
* **Readable HTML Source:** Uses multi-line templates and HTML character escaping (`&`, `<`, `>`, `"`).

## Project Structure

```text
.
└── src/
      ├── DirectoryProcessor.java
      ├── FileNameComparator.java
      ├── GalleryGenerator.java
      └── Main.java
