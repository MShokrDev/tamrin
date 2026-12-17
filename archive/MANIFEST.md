# Archive — things removed from the app

Nothing in this folder is compiled. It exists so that a feature, screen or control that gets
removed can be put back later instead of being rebuilt from memory.

## When something is removed

1. Move its source out of `app/src/` into `archive/<name>/`, keeping the file names.
2. Add one line to the table below: what it was, the date it went, and the one place it was
   wired in (file and line).
3. Delete nothing else. That wiring line is the whole cost of putting it back.

## The table

| What it was | Removed | Was wired in |
| --- | --- | --- |
| _nothing archived yet_ | | |

## Putting one back

1. Move the files from `archive/<name>/` back to their original paths, which the line in the
   table records.
2. Re-add the one wiring line it names.
3. Build. Nothing else has to change.
