# Swing Application with Database Connectivity, Chart and JSON Export

## Purpose
This application is a Java Swing-based tool that visualizes data from a database using a bar chart and provides functionality to export the visualization as a PDF and the raw data as a JSON file.

## Technologies and Libraries Used
- **Java 21**: Core programming language.
- **Swing**: Framework for the graphical user interface.
- **MS SQL Server**: Remote database provided for the assignment.
- **Hibernate (with Jakarta Persistence)**: Object-Relational Mapping (ORM) framework for database connectivity.
- **Lombok**: To reduce boilerplate code (Getters, Setters, etc.).
- **Jackson (databind)**: For converting Java objects to JSON.
- **JFreeChart**: For creating graphical charts.
- **OpenPDF**: For generating PDF documents.

## Structure of the Main Classes
- `at.fvie.swingapp.entity.Item`: The Hibernate entity class representing the database table `items`.
- `at.fvie.swingapp.dao.ItemDAO`: Data Access Object for handling database operations.
- `at.fvie.swingapp.gui.MainFrame`: The main Swing window containing the chart and export buttons.
- `at.fvie.swingapp.util.HibernateUtil`: Helper class to manage the Hibernate `SessionFactory`.
- `at.fvie.swingapp.util.DataInitializer`: Utility to handle initial data (disabled for production DB).

## Database Mapping
The `Item` class is mapped to the `items` table in the `hopperdb` database.
- `id`: Primary key.
- `name`: Name of the item.
- `category`: Category for grouping (used in the chart).
- `value`: Numerical value for aggregation.
- `quantity`: Number of items.

## Functionality of the Chart
Upon startup, the application fetches records from the `items` table. It aggregates the `value` of items grouped by their `category` and displays this information in a Bar Chart.

## Functionality of the PDF Export
The "Export as PDF" button captures the JFreeChart component and draws it onto a PDF document using the OpenPDF library. The resulting PDF is saved in the `output/` directory.

## Functionality of the JSON Export
The "Export" button retrieves all records from the database and uses Jackson to serialize them into `data_export.json` in the `output/` directory.

## Instructions for Running the Application
1. The application is configured to connect to the MS SQL Server at `185.119.119.126`.
2. Run the `at.fvie.swingapp.gui.MainFrame` class.
3. Use the "Refresh" button if data needs to be reloaded.
