Import the class `java.io.File` into your namespace with `import`, so that you can write just `File`. Then write
`file-name`, which takes a path string and returns the last part of it (the file's name), using a `File` object and its
`getName` method. `(file-name "notes/todo.txt")` is `"todo.txt"`.
