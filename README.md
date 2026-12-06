# DoGether

**Domain:** Productivity

DoGether is an application that helps people do things together. Users can create **boards** to organize tasks and track progress. Boards can be solo or shared, so families, friends or coworkers can work together on a communal board. Completing tasks unlocks customizable cosmetics (stickers) to create a cozy digital working environment, rewarding users for hard work and encouraging productivity, together.

DoGether is a Java Swing application built with Clean Architecture and the SOLID principles for CSC207 at the University of Toronto.

## Contents

- [Team](#team)
- [User stories](#user-stories)
- [Use cases](#use-cases)
- [Minimal viable product (MVP)](#minimal-viable-product-mvp)
- [Entities](#entities)
- [APIs](#apis)
- [Design](#design)
- [How to run](#how-to-run)
- [Code quality: Checkstyle](#code-quality-checkstyle)
- [Screenshots](#screenshots)

---

## Team

| Team member | GitHub | User story |
|---|---|---|
| Ehinomen Ewalefoh | [@Nomen-code](https://github.com/Nomen-code) | 1: Accounts (sign up, log in, log out) |
| Vida Enyichukwu Udensi | [@Vida-si](https://github.com/Vida-si) | 2: Home dashboard |
| Andrew Koes | [@ARKLightning06](https://github.com/ARKLightning06) | 3: Create and share boards |
| Mostafa Hasan | [@mostafah21](https://github.com/mostafah21) | 4: Add, edit and complete tasks |
| Maria Victoria Ramos Sanchez | [@mavisa1618-droid](https://github.com/mavisa1618-droid) | 5: Track progress and filter tasks |
| Marina Mendieta Rodriguez Ramos | [@marinamen](https://github.com/marinamen) | 6: Personalize boards with stickers |

---

## User stories

1. As a DoGether user, I want to register an account, which I can log into and log out of, with a username and password, so that my boards and tasks are saved and linked to me. **(Ehinomen)**
2. As a DoGether user, I want to see a home dashboard listing all my boards, so that I can quickly find and enter the one I want to use. **(Vida)**
3. As a DoGether user, I want to create a new board and invite others by their username, so that my group can join a shared to-do space. **(Andrew)**
4. As a board member, I want to add tasks to my personal list, the board's shared list or another member's list, and be able to edit and complete them, so that everyone knows what needs to get done and what is done. **(Mostafa)**
5. As a board member, I want to see how many tasks I've completed and filter tasks by status, so that I can track my progress and stay organized. **(Mavi)**
6. As a board member, I want to search for and add graphics, images and stickers to my board, so that each space feels personal to me or to my group. **(Marina)**

---

## Use cases

Each use case is led by the team member shown in brackets. The format follows the [CSC207 course notes on use cases](https://github.com/CSC207-UofT/207-course-notes/blob/main/08-program-specification.md#84-use-cases).

### Accounts (Ehinomen)

#### Register an account
- **Primary actor:** A DoGether user
- **Preconditions:** The user does not already have an account.
- **Trigger:** The user clicks the "Register" button.
- **Success outcome:** The user has a registered account, is taken to the log in page, and can log in.

**Main success scenario**
1. The user clicks the "Register" button on the home page.
2. The user is taken to the registration page.
3. The user enters a username that is not in use and sets a password.
4. The system registers the user and saves their details.
5. The user is redirected to the log in page.

**Extensions**
- 3a. The username is already in use: the system asks the user for a different username.
- 4a. The user already has an account: the user is redirected to the log in page.

#### Log in
- **Primary actor:** A DoGether user
- **Preconditions:** The user already has an account.
- **Trigger:** The user clicks the "Log in" button.
- **Success outcome:** The user is logged into their account.

**Main success scenario**
1. The user clicks the "Log in" button.
2. The user is taken to the log in page.
3. The user enters their username and password.
4. The user is redirected to the dashboard.

**Extensions**
- 3a. The username is not found: the user is redirected to the registration page.
- 4a. The password is incorrect: the system tells the user so they can enter the right password.

#### Log out
- **Primary actor:** A DoGether user
- **Preconditions:** The user is logged in.
- **Trigger:** The user clicks the "Log out" button.
- **Success outcome:** The user is logged out and redirected to the home page.

**Main success scenario**
1. The user is on the dashboard.
2. The user clicks the "Log out" button.
3. The user is logged out and redirected to the home page.

**Extensions:** None

### Home dashboard (Vida)

#### View dashboard (from a board)
- **Primary actor:** A DoGether user
- **Preconditions:** The user is logged in and is in a board.
- **Trigger:** The user clicks the home button.
- **Success outcome:** The home dashboard shows all the boards the user owns or is a member of.

**Main success scenario**
1. The user clicks the home button.
2. The system closes the board.
3. The system retrieves all the boards the user owns or is a member of.
4. The system shows the boards as a list on the home dashboard.

**Extensions**
- 3a. The system cannot load the boards: it shows an error message with the option to try again, and the use case ends.
- 3b. A board was deleted or the user's access was removed: the system leaves that board out of the list and continues from step 4.
- 4a. The user has no boards: the system shows an empty dashboard with an option to create a new board, and the use case ends.

#### Open a board
- **Primary actor:** A DoGether user
- **Preconditions:** The user is logged in and is on the home dashboard.
- **Trigger:** The user selects a board on the dashboard.
- **Success outcome:** The selected board opens and the user can view and work on its tasks.

**Main success scenario**
1. The user opens the home dashboard.
2. The system retrieves all the boards the user is part of.
3. The system shows the boards as a list.
4. The user selects a board.
5. The system checks that the user still has access to the board.
6. The system opens the selected board.

**Extensions**
- 2a. The system cannot load the boards: it shows an error message with a try again option.
- 3a. The user has no boards: the system shows an empty dashboard with an option to create a new board.
- 5a. The user's access to the board was removed: the system says the board is unavailable and refreshes the dashboard.
- 5b. The board was deleted: the system says the board no longer exists and refreshes the dashboard.

### Create and share boards (Andrew)

#### Create a shareable board
- **Primary actor:** A user starting their board
- **Preconditions:** The user is logged in and is on the dashboard, and knows how to find the users they want to share the board with.
- **Trigger:** The user clicks the button to make a board.
- **Success outcome:** The board is created and the user can access it. Everyone the board is shared with receives an invitation to join it.

**Main success scenario**
1. The user asks the system to create a board.
2. The user enters the users to share it with and chooses what permissions each will have.
3. The system creates a new, blank board.
4. The system records a share invitation, with permissions, for each person the board was shared with.
5. The system notifies those users of their invitation.
6. The user can see and edit the board.
7. Once they accept their invitations, the other users can see and edit the board.

**Extensions**
- 4a. An entered user does not exist: the system tells the user it is invalid, does not record an invitation, and the use case ends.
- 7a. The user cancels an invitation: the system deletes the recorded invitation and notifies the invited user.
- 7b. The user changes someone's permissions: the system updates the recorded permissions and notifies that user.

### Tasks (Mostafa)

#### Add a task
- **Primary actor:** The board member adding the task
- **Preconditions:** The user is logged in and is a member of the board.
- **Trigger:** The board member clicks the "Add task" button on the board.
- **Success outcome:** The task is added with the chosen details, shown on the to-do list of every board member it is assigned to, and saved.

**Main success scenario**
1. The board member clicks the "Add task" button.
2. A window with the task options appears (name, description, deadline, assigned members, colour, current status).
3. The user enters the task details.
4. The user clicks the create button.
5. The system records the task as created and saves it.

**Extensions**
- 5a. The task cannot be saved: the system tells the user the task could not be created, and the use case ends without creating it.

#### Edit a task
- **Primary actor:** The board member editing the task
- **Preconditions:** The user is logged in and is a member of the board.
- **Trigger:** The board member clicks the three dots on the task they want to edit.
- **Success outcome:** The task is updated with the new details, saved, and the changes show up for other users.

**Main success scenario**
1. The board member clicks the three dots on the task.
2. The user chooses "Edit task".
3. The system checks that the board member has permission to edit tasks.
4. The system shows a window for editing the task (name, description, deadline, assigned members, colour, current status).
5. The user enters the changes.
6. The user clicks the update button.
7. The system checks that the changes are valid.
8. The system records the task as updated and saves it.
9. The changes show up on the right to-do lists.

**Extensions**
- 3a. The board member does not have permission: the system tells the user, and the use case ends.
- 7a. Some information is invalid: the system tells the user which, and the use case returns to step 5.
- 8a. The task cannot be saved: the system tells the user the task could not be edited, and the use case ends without saving.

#### Complete a task
- **Primary actor:** The board member who has finished the task
- **Preconditions:** The user is logged in and is a member of the board the task is on.
- **Trigger:** The board member clicks the complete button on the task.
- **Success outcome:** The task is saved as complete for the user, and the display shows it as complete.

**Main success scenario**
1. The board member clicks the complete button.
2. The system checks that the user was assigned the task.
3. The system marks the task as complete for this user.
4. The system saves the completion.
5. The display updates to show the task is complete.

**Extensions**
- 2a. The board member was not assigned the task: the system tells the user they cannot complete it, and the use case ends.
- 3a. The board member already completed the task: the system tells the user, and the use case ends.
- 4a. The completion cannot be saved: the system tells the user the task could not be completed, and the use case ends without saving.

### Progress and filtering (Mavi)

#### View my task completion count
- **Primary actor:** A board member who wants to track their own progress
- **Preconditions:** The user is logged in, is a member of the board, and has at least one task assigned on it.
- **Trigger:** The user opens their board and looks at the progress section.
- **Success outcome:** The user sees how many of their own tasks on the board they have completed, out of all the tasks assigned to them.

**Main success scenario**
1. The user opens a board they are a member of.
2. The system retrieves all the tasks assigned to the user on that board.
3. The system counts how many of those tasks the user has completed.
4. The system shows the count to the user (for example "3 of 7 tasks completed").

**Extensions**
- 2a. The user has no tasks assigned on this board: the system shows "No tasks assigned to you yet", and the use case ends.

#### Filter tasks by status and/or member
- **Primary actor:** A board member who wants to organize the task view
- **Preconditions:** The user is logged in, is a member of the board, and the board has at least one task.
- **Trigger:** The user clicks a status button (All, To do, In progress or Done), ticks "Only my tasks", or both.
- **Success outcome:** The board itself shows only the tasks that match, and the progress count still counts every task.

**Main success scenario**
1. The user opens a board they are a member of.
2. The system shows all the tasks on the board, with the All button selected.
3. The user clicks a status button, ticks "Only my tasks", or both.
4. The system keeps only the tasks that match the chosen status and, if ticked, are assigned to the user.
5. The board shows only those tasks, hides any list with no matching tasks, and shows how many tasks match.

**Extensions**
- 4a. No tasks match: the board shows "No tasks match this filter."
- 4b. The user clicks All or unticks "Only my tasks": the system re-applies whatever is still chosen and continues from step 5.
- 4c. The board can't be loaded: the system shows "Couldn't load the board. Try again."

#### Name lists and move tasks between them
- **Primary actor:** A board member who can edit the board
- **Preconditions:** The user is logged in, can edit the board, and the board has at least one shared task (a task with two or more people).
- **Trigger:** The user clicks a shared list's title, clicks Move on a shared task, or picks a list in the task editor.
- **Success outcome:** The list has its new name, or the task is in the list the user picked, and it's saved.

**Main success scenario**
1. The user clicks a shared list's title, for example "Shared".
2. The title turns into a text box and the user types a new name, for example "Kitchen", and presses Enter.
3. The system renames the list for every task in it and saves the board.
4. The user clicks Move on a shared task and picks a list, or types a new one like "Trash".
5. The system puts the task in that list and saves the board.

**Extensions**
- 2a. The user presses Escape or keeps the same name: nothing changes.
- 3a. The name is empty, longer than 30 characters, is "Unassigned", or ends in "'s list": the system shows why, and nothing changes.
- 4a. The task has only one person: it stays in that person's own list, so Move is turned off.
- 4b. The user can only view the board: the system says they don't have permission to change lists.
- 4c. The task has nobody assigned: it stays in the Unassigned list, so Move is turned off until people are added.

### Stickers (Marina)

#### Search for a sticker
- **Primary actor:** A board member who wants to personalize the board
- **Preconditions:** The user is logged in and is viewing the board.
- **Trigger:** The board member clicks the "Add sticker" button.
- **Success outcome:** The user sees stickers that match their search term.

**Main success scenario**
1. The board member clicks the "Add sticker" button.
2. The system opens a sticker panel with a search bar.
3. The user types a search term and submits it.
4. The system searches for matching stickers.
5. The system shows the results as a grid of thumbnails.

**Extensions**
- 3a. The search is empty: the system asks for a search term and returns to step 3.
- 4a. The sticker search service cannot be reached: the system shows an error with a "Try again" option. If the user tries again, the use case returns to step 4; otherwise it ends.
- 4b. No stickers match: the system shows "No stickers found for [term]" and returns to step 3.

#### Add a sticker to a board
- **Primary actor:** A board member who wants to personalize the board
- **Preconditions:** The user is logged in, is a member of the board, and sticker search results are showing.
- **Trigger:** The user clicks a sticker in the search results.
- **Success outcome:** The sticker is saved on the board at the chosen position, and all board members can see it.

**Main success scenario**
1. The board member clicks a sticker in the search results.
2. The system checks that the board has at least as many completed tasks as stickers.
3. The system places the sticker on the board at a default position.
4. The board member drags the sticker where they want it.
5. The system saves the sticker and its position to the board.

**Extensions**
- 2a. The board has reached the maximum number of stickers: the system asks the user to remove a sticker first, and the use case ends.
- 4a. The board member does not move the sticker: it keeps its default position, and the use case continues at step 5.
- 5a. The sticker cannot be saved: the system removes it from the view and shows an error with a try again option.

#### Remove a sticker from a board
- **Primary actor:** A board member who wants to change how the board looks
- **Preconditions:** The user is logged in and is viewing a board they are a member of.
- **Trigger:** The user clicks the x on a sticker they are hovering over.
- **Success outcome:** The sticker is removed from the board for all members.

**Main success scenario**
1. The user clicks the x on a sticker.
2. The system asks the user to confirm.
3. The user confirms.
4. The system deletes the sticker from the board.
5. The board updates without the sticker.

**Extensions**
- 3a. The user cancels: the sticker stays on the board.
- 4a. The sticker cannot be deleted: the system shows an error, and the sticker stays.

---

## Minimal viable product (MVP)

| Team member | MVP use cases |
|---|---|
| Ehinomen Ewalefoh | Register an account, Log in, Log out |
| Vida Enyichukwu Udensi | View dashboard, Open a board |
| Andrew Koes | Create a shareable board |
| Mostafa Hasan | Add a task, Edit a task, Complete a task |
| Maria Victoria Ramos Sanchez | View my task completion count, Filter tasks by status and/or member, Name lists and move tasks between them |
| Marina Mendieta Rodriguez Ramos | Search for a sticker, Add a sticker to a board, Remove a sticker from a board |

---

## Entities

| Entity | What it represents |
|---|---|
| `User` | An account, with a username and password. Created by `UserFactory`. |
| `Board` | A shared space with a title, an owner, members and their permissions, tasks, and placed stickers (up to 20). Created by `BoardFactory`. |
| `Task` | A to-do item with a name, description, deadline, colour, status and assignees. Tracks which assignees have completed it. Created by `TaskFactory`. |
| `TaskStatus` | To do, In progress or Done. |
| `Permission` | Whether a board member can view or edit the board. |
| `Invitation` | An invitation for a user to join a board, with the permission they will have. |
| `Sticker` | A sticker found through sticker search: an id, a title and an image URL. |
| `PlacedSticker` | A sticker placed on a board at an x, y position, with who added it. Created by `PlacedStickerFactory`. |

---

## APIs

**GIPHY API** (Stickers search endpoint)
- **Documentation:** https://developers.giphy.com/docs/api/endpoint#search
- **How it is used:** When a board member searches for a sticker, DoGether sends their search term to GIPHY's sticker search endpoint and shows the results as a grid of thumbnails. The member can pick a sticker and place it on their board. Only the sticker's GIPHY id, image URL and position are saved with the board.

**Pixabay API**
- **Documentation:** https://pixabay.com/api/docs/
- **How it is used:** Sticker search also asks Pixabay for matching images, and the results from both sources are combined into one grid. Searches are cached so repeating a search doesn't call the APIs again.

**Firebase Realtime Database** (REST API)
- **Documentation:** https://firebase.google.com/docs/reference/rest/database
- **How it is used:** Boards, with their tasks, members and stickers, are saved to and loaded from Firebase as JSON, so every member of a board sees the same data on their own computer.

---

## Design

- **UML class diagram:** [`docs/DoGether_CA_UML.pdf`](docs/DoGether_CA_UML.pdf). Page 1 shows every use case together, and pages 2–7 show each team member's use cases on their own. (This is our planned design; the code may differ in small ways as we build it.)
- **Clean Architecture:** the code is split into layers, and each layer only depends on the ones inside it:

```
src/main/java/
├── entity/              Enterprise business rules: User, Board, Task, Sticker, ...
├── use_case/            Application business rules: one package per use case
│                        (input/output data, boundaries, interactor, data access interface)
├── interface_adapter/   Controllers, presenters, view models and their states
├── data_access/         Firebase storage and the GIPHY/Pixabay sticker search
├── view/                Swing views
└── app/Main.java        Builds everything and opens the window
```

---

## How to run

**Requirements:** Java 11 or newer and Maven (IntelliJ IDEA includes both).

1. Clone the repository and open it in IntelliJ.
2. Set these environment variables in the run configuration for `app.Main` (**Run → Edit Configurations → Environment variables**). Never commit these values.
   - `GIPHY_API_KEY`: a GIPHY API key
   - `PIXABAY_API_KEY`: a Pixabay API key
   - `FIREBASE_DB_URL`: the team's Firebase Realtime Database URL
3. Run `app.Main`.

**Run the tests:**

```bash
mvn test
```

---

## Code quality: Checkstyle

Our style rules are in [`checkstyle.xml`](checkstyle.xml): 4-space indentation, 120-character lines,
naming, imports, braces, whitespace, and common bug checks. Run them from the project root
(requires Java 11+):

```bash
mvn org.apache.maven.plugins:maven-checkstyle-plugin:3.3.1:check -Dcheckstyle.config.location=checkstyle.xml -Dcheckstyle.consoleOutput=true -Dcheckstyle.includeTestSourceDirectory=true -Dcheckstyle.failOnViolation=false -Dcheckstyle.violationSeverity=error
```

Problems are listed as `[WARN]` lines and never fail the build. For warnings inside IntelliJ,
install the **CheckStyle-IDEA** plugin and add `checkstyle.xml` as a configuration file
(Settings → Tools → Checkstyle).

---

## Screenshots

Coming soon, once the screens are connected in `Main`.
