`overlap?` is defined. Write `collision-system`, which takes a world and `dt`. Every bullet that overlaps an enemy is removed, and so is every enemy that a bullet overlaps. The score grows by 10 for each enemy removed (an enemy that two bullets touch is removed and counted only once). `:bullets` and `:enemies` stay
vectors. If there are no hits, the world is the same.
