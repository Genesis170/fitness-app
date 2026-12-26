CREATE TABLE exercises (
                           id           UUID        PRIMARY KEY,
                           name         VARCHAR(50) NOT NULL,
                           equipment    VARCHAR(30) NOT NULL,
                           muscle_group VARCHAR(30) NOT NULL
);

CREATE UNIQUE INDEX uk_exercises_name_lower ON exercises (lower(name));