# Inventory Management System

A beginner-friendly inventory web application using **Core Java, HTML and CSS**. No external frameworks, database, Maven, Tomcat or JavaScript.

## Features
- Add, view, edit and delete products.
- Search by product ID or name.
- Calculate total inventory value and count low-stock products (quantity below 5).
- Validate product inputs and prevent duplicate IDs.

## Structure
- `Product.java`: product fields, stock status and value calculation.
- `Inventory.java`: CRUD operations using an ArrayList.
- `Main.java`: built-in Java HTTP server, HTML form handling and page rendering.
- `index.html`: dashboard template.
- `style.css`: responsive styling.

## Run
Use JDK 17 or later. Open a terminal in the repository root:
```sh
javac Product.java Inventory.java Main.java
java Main
```
Visit http://localhost:8080 in your browser. Stop with Ctrl+C.

This is a local learning project, not a hosted application. No IDE or external dependencies are needed. The repository can be viewed online without installing anything, but running needs a JDK. Products are stored in an ArrayList and reset when the server restarts.

## Java concepts
Classes, constructors, variables, methods, loops, conditions, ArrayList, basic exception handling and HTTP form requests.
