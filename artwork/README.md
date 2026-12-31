# Artwork provenance

- `piskel_sources/` contains the editable Piskel files from both the archive root and the nested project folder. `original_oop_game_files/` retains the full extracted second ZIP, including all original paths and exports.
- `contra_prototype/` preserves the separate early ContraHaha Java prototype and its source images.
- `original_soldierwars/` preserves the earlier SoldierWars movement-animation prototype.
- `tutorial_original_player_sprites.png` is the player atlas from KaarinGaming's tutorial source, retained as a reference.
- `../res/custom_player/` contains the extracted, normalized frames used by the reconstructed game.

The pink soldier artwork was drawn by the project author in Piskel, using the classic Contra soldier as visual inspiration.
- `original_oop_game_files/` preserves the full extracted contents of the second original ZIP, including its older SoldierWars copy, the ContraHaha prototype, image exports, ZIPs, and Piskel projects that were not used directly in the current player.


The four runtime death frames are cropped from the final row of `original_soldierwars/player.png`. They match frames 28–31 in the editable `piskel_sources/nested_project/player-20231203-221331.piskel` timeline, preserving the author's separate pink-soldier death animation. The prone poses remain separate runtime frames and are used for the in-game Down/S action.

No dedicated rifle-bash sequence was present in the supplied Piskel timeline or exported frame sets. The melee action therefore animates the supplied side-aim pose and extends the existing rifle in-game, matching the remembered visual without substituting unrelated artwork. The charged dash keeps the Episode 28 power-attack movement/damage behavior and animates the pink soldier's own run cycle with dash trails.
