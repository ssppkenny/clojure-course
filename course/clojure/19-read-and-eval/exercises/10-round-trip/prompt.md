`event->json` writes an event map to JSON. An event has a keyword `:kind`, a set of `:tags` and an `:at` time as a
`java.time.Instant`. Write `json->event`, which reads that JSON back and restores every type, so that
`(json->event (event->json e))` equals `e`.
