# Docket – Requirements

**Docket** is a personal to-do application to replace Todoist. Basic Todoist functionality is enough; goal is independence from Todoist and no paid features.

Status: draft, 8 December 2026\.

## 1\. Non-functional requirements

- **Deployment:** backend runs as a Docker deployment.  
- **Persistence:** plain files (Markdown), no database. See section 6 for the storage structure.  
- **Clients:** a web app (browser on a computer) and an Android app (phone).  
- **Network and security:** everything runs inside a private VPN. No authentication.  
- **Users:** single user. No multi-user support (for now).  
- **Offline (Android):** items can be created, viewed, edited and completed while offline. Data, including attached pictures, is kept locally on the phone and synchronised when the phone is back on the VPN.  
- **Conflict handling:** when the same item is changed in two places, the latest change wins, and the user gets a warning.

## 2\. Data model

### Project

- Items belong to a project.  
- **Inbox:** items without a project are shown in the Inbox.

### To-do item

- Title  
- Free-text description  
- Project (or none → Inbox)  
- Due date (optional)  
- Subtasks: a bulleted list, each subtask with its own checkbox, ticked off separately.  
  - Example: item "Shopping" with the shopping list as subtasks.  
  - Completing all subtasks does not complete the parent; the parent is closed by hand.  
- Attachments: files or pictures (usually pictures).  
  - Example: photo of a recipe attached to the "Shopping" item, viewed in the store.

## 3\. Shared behaviour (web and Android)

- Due date is always shown; shown in red when overdue.  
- Virtual folder **Overdue** listing all overdue items.  
- Virtual folder **Today** listing all items due today.

## 4\. Web app

- Full management tool for the to-do list, and also used day to day for working with items.  
- Completed items can be viewed (via configuration or extended navigation).  
- **Drop to create:** dropping a file onto the web app creates a new item with the file attached.

## 5\. Android app

Kept very simple.

- View projects, Inbox, Today and Overdue.  
- Create items.  
- Edit the contents of an item.  
- Complete items and tick off subtasks.  
- Move an item to another project: when an item is open, its project is shown in a dropdown; selecting another project moves the item.  
- Camera icon when creating an item, to take a photo and attach it directly.  
- View attached pictures when opening an item.  
- Completed items are hidden.  
- **Share target:** the app appears in the Android share menu. Sharing a file, photo or link from another app creates a new item in the Inbox with the shared content attached.

## 6\. Storage

- One folder per project, plus an **Inbox** folder.  
- One Markdown file per item:  
  - Header with title, due date and done status.  
  - Body with the free-text description.  
  - Subtasks as a Markdown checkbox list.  
- Attachments stored in a subfolder next to the item.  
- Completed items are moved to an **Archive** folder.

### Direct editing in any editor

- The storage folder can be shared over the network or mounted on a computer, so items can be opened and edited by hand in any editor (e.g. VS Code, Obsidian).  
- The backend detects changes to the files made outside the app and reloads them.  
- The backend copes with small formatting mistakes in hand-edited files.

## 7\. Technology stack

Guiding principle: as little new technology as possible; Kotlin throughout. Development is done with Claude Code.

| Part | Choice |
| :---- | :---- |
| Backend | Kotlin with Spring Boot (lightweight), deployed in Docker |
| Android app | Kotlin with Jetpack Compose |
| Web front end | Thymeleaf \+ htmx, server-rendered by the Spring Boot backend – see below |

- The backend exposes a clean API for the Android app, so the web front end can be replaced later without changing the rest.

### Web front end – decision

**Decision (10 December 2026): Option A, Thymeleaf \+ htmx.** Option B is kept below for reference.

**Option A (chosen): Thymeleaf \+ htmx (server-rendered by the Spring Boot backend)**

- Mature, simple and stable; no JavaScript framework.  
- Ticking off items, editing and switching projects work without full page reloads.  
- Dropping a file to create an item needs only a few lines of JavaScript.  
- Downside: a second UI approach next to Jetpack Compose.

**Option B (not chosen): Compose Multiplatform (web via WebAssembly)**

- Same UI technology and code as the Android app; all Kotlin.  
- Downsides: web support is less mature, fewer libraries and less documentation, larger first page load, pages behave less like a normal website (e.g. text selection), file drop may need a workaround.  
- Acceptable for a single-user personal app inside the VPN.

## 8\. Out of scope (for now)

- Authentication and multi-user support.  
- Labels, priorities, recurring tasks and reminders/notifications.  
- Quick-add home-screen widget on Android (to be reconsidered later).  
- Search across all items (to be reconsidered later).