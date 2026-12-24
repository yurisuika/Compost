Introducing strict compostable matching!

Changes:
- Added optional `mode` predicate to `match_compostable` condition to offer stricter matching against the `items` predicate. Options are `any`, `any_only`, `all`, or `all_only` (defaults to `any`).
- Changed `match_compostable` condition in 1.16 to use a list of `item` predicates under `predicates` (ItemPredicate uses a singular item in this version).
- Changed `match_compostable` condition to ensure `items` predicate is required in all versions (no point in it being optional).
- Changed default data pack to showcase the new predicate and some other improvements.