-- Create the todos table (matching JavaFX schema)
CREATE TABLE todos (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    title TEXT NOT NULL,
    description TEXT DEFAULT '',
    completed INTEGER DEFAULT 0 CHECK(completed IN (0, 1)),
    priority INTEGER DEFAULT 1 CHECK(priority IN (1, 2, 3)),
    created_date TEXT DEFAULT CURRENT_TIMESTAMP,
    updated_date TEXT DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes for better query performance
CREATE INDEX idx_todos_completed ON todos(completed);
CREATE INDEX idx_todos_priority ON todos(priority);
CREATE INDEX idx_todos_created_date ON todos(created_date);

-- Create trigger to automatically update updated_date on record changes
CREATE TRIGGER update_todos_timestamp
    AFTER UPDATE ON todos
BEGIN
    UPDATE todos SET updated_date = CURRENT_TIMESTAMP WHERE id = NEW.id;
END;