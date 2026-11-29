CANDY COURIER - OPTIONAL APPENDIX FILE I/O

This folder contains text versions of the data in Appendices C, D, and E
of the CCPROG3 Candy Courier MCO specification.

FILES
- appendix_c_factories.txt: factory definitions used by the model.
- appendix_d_orders.txt: House A through House P order definitions used by the model.
- appendix_e_visual_notes.txt: a readable reference version of the visual notes.

SETTINGS
The Settings screen has an option named "Load Factory and House Data from
Appendix Text Files". When checked, the application reads Appendix C and D
from these text files. When unchecked, the built-in factory and house
definitions are used instead. The values are intended to produce the same
base game progression in either case. If an external file is missing or
invalid, the application automatically falls back to built-in definitions.

The Appendix E text is provided as a reference and can be opened from the
Settings screen. Appendix E is visual material; the runtime factory and house
placements are derived from the explicit introduction coordinates in
Appendices C and D. The Settings option applies to new adventures; an already
saved adventure retains the data definitions it was created with.

The visual reference notes also identify two source inconsistencies: Appendix
E's candy-to-factory matrix lists Factory X for Candy Cane although Appendix C
does not; Appendix D gives House E the same final coordinate as House D. The
application follows Appendix C for factory contents and uses House E's
introduction coordinate with the normal world-expansion offset.

FILE FORMATS
Appendix C:
name|introducedRank|introductionRow|introductionColumn|type:flavor;type:flavor

Appendix D:
name|introducedRank|introductionRow|introductionColumn|xpReward|type:flavor:quantity;type:flavor:quantity

Lines beginning with # are comments. Do not use the |, ;, or : characters
inside names or values because they separate fields.

BASE REQUIREMENTS
This File I/O option is a data-source option only. It does not change the
required rank thresholds, movement, inventory capacity, factory production
rules, candy requirements, house orders, XP rewards, or leaderboard ranking.

Appendix D records include both introducedRank and accomplishableRank. The accomplishable rank is retained as specification metadata; it does not independently change the base delivery rules.
