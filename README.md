# To-Do App

![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![Android Views](https://img.shields.io/badge/UI-RecyclerView-3DDC84?style=flat-square&logo=android&logoColor=white)
![Room](https://img.shields.io/badge/Room-local%20DB-3DDC84?style=flat-square&logo=android&logoColor=white)

A to-do list Android app built with classic Views: tasks with priorities, stored locally in **Room** and managed through **MVVM**.

> Ukrainian version: [README.uk.md](README.uk.md)

## Features

- Add and edit tasks in a dialog
- Priorities (high / medium / low) with color indicators
- Mark tasks as done (strikethrough)
- Swipe left to delete
- Data persisted in Room

## Architecture

`MainActivity` → `TaskViewModel` → `TaskRepository` → `TaskDao` / `TaskDatabase` (Room, with type converters)

## Tech stack

Kotlin · RecyclerView + ItemTouchHelper · Room · ViewModel · Material Components

## Run locally

Open in Android Studio, let Gradle sync, run on an emulator or device.
