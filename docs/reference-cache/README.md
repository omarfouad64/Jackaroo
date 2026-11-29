# Reference PDF cache

This folder mirrors the [root reference folder](../../ref/). The Markdown was generated locally with Nutrient PDF to Markdown 1.4.3 in Standard mode. Use the saved Markdown for searches and cite the original PDFs for course requirements. For a layout-dependent question, inspect the figures exported through the skill alongside the corresponding section.

To refresh a file, compare its PDF SHA-256 to the manifest below with `Get-FileHash -Algorithm SHA256` on Windows or `sha256sum` on Linux. Reconvert only a changed or missing file using the PDF to Markdown skill and update its hash after verifying that the new output contains text. Run `$SKILL_DIR/bin/pdf-to-markdown INPUT.pdf OUTPUT.md` where the shell wrapper is available, or `nutrient-windows-amd64.exe pdf-to-markdown INPUT.pdf OUTPUT.md` with the installed Windows executable. Quote paths containing spaces.

Keep the team roster conversion local because it contains student details.

Game Description and Milestone 3 Description also use `--enable-image-export`. Their `_resources` folders supply the diagrams and checklist images embedded in the Markdown. The searchable summaries of Figure 4 and the section 2 checklist were checked against the exported images. When refreshing either source, update its summary against the new images and keep Markdown image links URL-encoded.

| PDF under `ref/` | Cached Markdown | PDF SHA-256 |
| --- | --- | --- |
| Game Description.pdf | [Game Description.md](Game%20Description.md) | `1536eb949aeecc74e39c8634ca6fcac323c073306ef4642279979bd228b9ff9a` |
| MS1/Milestone 1 Description.pdf | [MS1/Milestone 1 Description.md](MS1/Milestone%201%20Description.md) | `0b9b255b11d110ec3f91432393d0678557b577fa9cc32c670538031ed7c55cfb` |
| MS1/Milestone 1 Submission Guidelines.pdf | [MS1/Milestone 1 Submission Guidelines.md](MS1/Milestone%201%20Submission%20Guidelines.md) | `78828e64f749d2d9496c98dae6169e9d67d509e4436e58f317d57c58fcaf205c` |
| MS2/Milestone 2 Description.pdf | [MS2/Milestone 2 Description.md](MS2/Milestone%202%20Description.md) | `db2d83515b86df08a6e7d2f2188bf6bd34e24a8a7e13eed9e9f2ff652e8f9d88` |
| MS3/Milestone 3 Bonus Submission Guidelines.pdf | [MS3/Milestone 3 Bonus Submission Guidelines.md](MS3/Milestone%203%20Bonus%20Submission%20Guidelines.md) | `f2b5620fffb0117e64cfb99bb46ff02d90ecb52a8fdc06c8e315a62bc326ca61` |
| MS3/Milestone 3 Description.pdf | [MS3/Milestone 3 Description.md](MS3/Milestone%203%20Description.md) | `c44d8e3f1da08fa244c2ca5424807f8ab0314e744dca1f9f4b13606b036423d2` |
| MS3/Milestone 3 Submission Guidelines.pdf | [MS3/Milestone 3 Submission Guidelines.md](MS3/Milestone%203%20Submission%20Guidelines.md) | `961652f900a6552eb3f4a7a59befef4b21b3ea5c585ffe0d05f2fafc12e0edbb` |
| Other/AI Tools Regulation.pdf | [Other/AI Tools Regulation.md](Other/AI%20Tools%20Regulation.md) | `db64e721d09648d3555cdda2f80dcb9aaf60a0b38bcd7762eb65fb8431948849` |
| Other/Prompting Guidelines.pdf | [Other/Prompting Guidelines.md](Other/Prompting%20Guidelines.md) | `9cbd8be2fb3b9bf23d52648d05ded703f2fa3a4066531e6b5a45d0e465a2c3e7` |
| Other/Updated Project Teams.pdf | Other/Updated Project Teams.md (local only) | `3d2c8a2cda8b05466a5893be0f15820b65b06b98d2eb1b491593a41e84e7fb6d` |
