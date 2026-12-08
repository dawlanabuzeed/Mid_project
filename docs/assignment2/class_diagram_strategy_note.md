# Strategy note for the ECB Class Diagram (add by hand in VP)

The VP PlantUML importer can't import a note attached to a class, so this note was removed from
`class_diagram_ecb.puml` before import (08.12). Add it in VP after the import:

1. Open the class diagram in `Assignment2/G10_Assignment2.vpp`.
2. Toolbar: **Note** -> place it to the right of `ReportGenerator`, paste the text below.
3. Toolbar: **Anchor** -> drag from the note to `ReportGenerator`.
4. Make the first line bold.

## Note text

**Design Pattern: Strategy**
ReportController holds a ReportGenerator and calls
generate(month) without knowing which report it is.
SlaReportGenerator and UtilizationReportGenerator are
concrete strategies.
Serves the project story (Reports): more reports of a similar
kind are expected, so adding one must need minimal work.
A new report type = one new class that extends
ReportGenerator, no change to ReportController.
