User records are nested maps such as `{:name "Ana" :password "x" :contact {:email "ana@example.org" :phone "123"}}`.
Write `public-profile`, which returns a map with only the user's `:name`, and an `:email` key holding the email from inside
`:contact`, or `"none"` if there is no email. The password and phone must not appear.
