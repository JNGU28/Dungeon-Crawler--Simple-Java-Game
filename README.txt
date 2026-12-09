This program is a dungeon explorer game ran with java Story <dungeon> <output_file> 
and prints a message if arguments are missing or dungeon file can not be opened. The story file 
contains SCENE | id | title | description lines and CHOICE | from_id | label | to_id | stat_index 
| stat_change | minimum_energy lines, with blank or # lines ignored. Scene text and choices are 
stored in 1d and 2d arrays indexed by scene id, while the player stats are stored in
the stats array (health,energy,gold). Method loadStory parses file, displayScene and displayChoices
print current state, processChoice reads and validates player choice with Scanner input, updateStats
applies a choice's stat change, isGameOver checks for either an ending scene or 0 health, and saveLog 
writes what the player did and final stats to an output file. I implemented 2 extensions: stat-gated 
choices, where options requiring more energy than player has are shown as locked and can't be selected,
and randomization, where Math.random() gives fighting the monster a 30% chance of defeat.
The included story file dungeon.txt has 9 scenes and 2 endings, escaping with treasure or dying.
Please enjoy, and thank you Dr.Julian for this semester.

