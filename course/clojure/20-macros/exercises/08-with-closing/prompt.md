`with-closing` binds a resource, runs the body and closes the resource, returning the body's value. But if the body throws,
the resource is never closed. Fix the macro so that it closes the resource whatever happens, and evaluates the resource
expression only once.
