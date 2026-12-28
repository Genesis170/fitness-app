CREATE TABLE workouts (
                          id         UUID PRIMARY KEY,
                          user_id    UUID        NOT NULL,
                          name       VARCHAR(50) NOT NULL,
                          note       VARCHAR(200),
                          started_at TIMESTAMPTZ NOT NULL,
                          ended_at   TIMESTAMPTZ
);

CREATE TABLE workout_exercises (
                                   id          UUID PRIMARY KEY,
                                   workout_id  UUID NOT NULL REFERENCES workouts (id) ON DELETE CASCADE,
                                   exercise_id UUID NOT NULL REFERENCES exercises (id),
                                   position    INT  NOT NULL
);

CREATE TABLE workout_sets (
                              id                  UUID PRIMARY KEY,
                              workout_exercise_id UUID    NOT NULL REFERENCES workout_exercises (id) ON DELETE CASCADE,
                              set_number          INT     NOT NULL,
                              reps                INT     NOT NULL CHECK (reps > 0),
                              weight_kg           NUMERIC(6,2) CHECK (weight_kg >= 0),
                              completed           BOOLEAN NOT NULL
);

CREATE INDEX idx_workouts_user ON workouts (user_id);
CREATE INDEX idx_we_workout ON workout_exercises (workout_id);
CREATE INDEX idx_ws_we ON workout_sets (workout_exercise_id);