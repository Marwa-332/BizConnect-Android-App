# AI Use Log — BizConnect (Group 02)

Kept in sync with Part C of the Milestone 2 submission PDF. AI tools are used as a development aid ("Pair Programmer"); the team reviews all output and can explain every decision.

## Milestone 1 (proposal)
| Tool | Where used | Pair Programmer or Ghost Writer? |
|---|---|---|
| ChatGPT | Project proposal: brainstorming ideas, organizing sections, refining sentences | Pair Programmer |
| Gemini | Explaining Android concepts, fixing layout issues, reviewing suggestions during planning | Pair Programmer |

## Milestone 2
| Stage / Week | Tool | Where used | Purpose, and what we did with the output |
|---|---|---|---|
| Stage 1, Wk 5–6 | Figma Make (Figma AI) | A3 UI prototype (bizconnect.figma.site) | We described our screens, user flows and style (colors, Arabic RTL with EN switch) and Figma Make generated the interactive prototype. We reviewed the generated screens and adjusted texts, flows and content to match our proposal features. |
| Stage 2, Wk 1 | Gemini | Part A (A1) | Used to refine the app recap and structure core features table. We reviewed the generated text and adjusted it to match our BizConnect project scope. |
| Stage 2, Wk 2 | Gemini | Part B (B2) | Used to structure the Clean Architecture and UDF workflow explanation. We verified the technical steps and integrated them into our documentation. |
| Stage 2, Wk 3 | Gemini | Part B (B3) | Used to outline and justify Jetpack Compose libraries (ViewModel, StateFlow, Room, Coil). We checked the justifications and adapted them to our app requirements. |
| Stage 2, Wk 4 | Gemini | Part B (B4) | Used to organize GitHub repository evidence and structure the project board tasks table. We applied the table format to our project files. |
| Stage 2, Wk 5 | Gemini | Part B & C (B5 & AI Log) | Used to format the final submission checklists and compile the AI use log entries. We verified all items against the rubric before final submission. |
| Stage 2, Wk 7 | Claude (Anthropic) | A2–A4, B2–B3, README.md, docs/*.md, architecture and navigation diagrams | We gave Claude our prototype link, our draft and the rubric. It completed the screen inventory and route table from our Figma screens, drew the proposed architecture and navigation diagrams from our layer table, expanded the library justifications, and formatted this PDF and the repository docs. The team reviewed the output against our prototype and each member reviewed the section she owns so she can explain it. |

## Milestone 3-A (database design)
| Tool | Where used | What it was used for | What we changed or checked ourselves |
|---|---|---|---|
| Figma Make (Figma AI) | Updated prototype (role themes, Reviews, Order Details screens) | Generated the prototype screens from our prompts after the instructor's comments | We reviewed the generated screens and theme colours and included all 38 screens in the screen-to-data map |
| Claude (Anthropic) | ER diagram, schema, screen-to-data map, Room plan, /docs/database, updated wireframes | Reviwed the table list, fields, keys and DAO queries from our prototype data and M2 architecture; check the ER diagram; reviwed the PDF | We done every table against our screens and M2 class names (ServiceProviderDao, BizConnectDatabase …), and each member managed the tables she owns |
## Milestone 3-B (Room database + localization, provider screens 13-17 and 19)
| Tool | Where used | What it was used for | What we changed or checked ourselves |
|---|---|---|---|
| Claude (Anthropic) | Screens 13-17 and 19 (ui/provider: Route, ViewModel and Screen files), the call changes in BizConnectNavHost.kt, PR #23 description | Converted my provider screens from SampleData to Route + ViewModel reading from the Room repositories, moved Arabic text to strings_lubna.xml, and drafted the PR text | I ran every screen on the emulator and tested form validation, that a submitted application is still saved after closing the app, rotation, and the EN/AR switch. I reviewed the code and can explain how each Route, ViewModel and event works |

## Integration fixes before the full app test (leader, after PRs #21–#27)
| Tool | Where used | What it was used for | What we changed or checked ourselves |
|---|---|---|---|
| Claude (Anthropic) | BizConnectNavHost.kt, Routes.kt, Rania's screens 06–12 merged from PR #26, ApplyViewModel.kt / ApplyScreen.kt (screen 14), Notifications screen 18 (NotificationsScreen.kt + NotificationsViewModel.kt), strings_lubna/haiat/rania.xml | At the leader's request: merged PR #26 into the current main without losing the merged work of PRs #23/#24 in BizConnectNavHost.kt, passed the real order code to Request Confirmed, made Apply show an error instead of closing the app when an opportunity is no longer active, converted screen 18 to Route + ViewModel reading notifications from Room, and fixed two Arabic strings | The leader reviewed every changed file, ran the full app (login with the three demo accounts, apply, book and pay, notifications, EN/AR switch) and merged the PR; Rania, Lubna and Haiat were told which lines in their files changed |

## Final fixes after the full app test (leader, 13 Dec 2026)
| Tool | Where used | What it was used for | What we changed or checked ourselves |
|---|---|---|---|
| Claude (Anthropic) | ForgotPasswordScreen.kt / ForgotPasswordViewModel.kt (screen 05), BizConnectNavHost.kt, Routes.kt, AuthRepository + RoomAuthRepository (resetPassword), ReviewsScreen.kt (screen 30), ProviderProfileScreen.kt / ProviderProfileViewModel.kt (screen 19), review notification in RoomServiceProviderRepository, strings_marwa/lubna/maha.xml | At the leader's request: made "Change password" in the provider, seeker and company profiles use Marwa's reset flow (10-second simulated link, then a new password saved in Room, then back to login), and let the provider see who rated her, the stars and the comment (read-only Reviews screen from her profile, plus a clearer notification) | The leader ran both flows on the emulator before merging; Marwa, Lubna, Maha and Lena were told which lines in their files changed |
