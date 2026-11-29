Contacts arrive in three formats, and the dispatch function `contact-format` is given. Define a multimethod
`normalize-contact` that uses it, with one method per format, each returning a map `{:name ... :email ...}`:

- `:pair`: `["Ana" "ana@example.org"]` (name first, then email);
- `:standard`: `{:name "Bo" :email "bo@example.org"}` (already standard);
- `:alternative`: `{:full-name "Cy" :mail "cy@example.org"}` (`:full-name` is the name, `:mail` the email).
