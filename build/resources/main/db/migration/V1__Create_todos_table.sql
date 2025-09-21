-- Create the todos table
CREATE TABLE todos (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    description TEXT NOT NULL,
    completed BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create index on completed status for better query performance
CREATE INDEX idx_todos_completed ON todos(completed);

-- Create index on created_at for ordering
CREATE INDEX idx_todos_created_at ON todos(created_at);