Introducing strict compostable matching!

Changes:
- Added optional `require_all` predicate to `match_compostable` condition to check whether all items set in the `items` predicate match the composted items (1.17+).
- Added optional `only_matched` predicate to `match_compostable` condition to check whether all composted items match the items set in the `items` predicate.
- Changed `match_compostable` condition to make `items` predicate required (no point in it being optional).
- Changed default data pack to showcase the new predicate and some other improvements.