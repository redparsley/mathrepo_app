-- Tables for the local version-1 question bank.
CREATE TABLE topics (
    id INTEGER PRIMARY KEY,
    name TEXT NOT NULL CHECK (length(trim(name)) > 0),
    is_available INTEGER NOT NULL CHECK (is_available IN (0, 1))
);

CREATE TABLE questions (
    id INTEGER PRIMARY KEY,
    topic_id INTEGER NOT NULL REFERENCES topics(id),
    expression TEXT NOT NULL CHECK (length(trim(expression)) > 0)
);

CREATE TABLE answers (
    id INTEGER PRIMARY KEY,
    question_id INTEGER NOT NULL REFERENCES questions(id),
    text TEXT NOT NULL CHECK (length(trim(text)) > 0),
    is_correct INTEGER NOT NULL CHECK (is_correct IN (0, 1))
);

CREATE INDEX idx_questions_topic ON questions(topic_id);
CREATE INDEX idx_answers_question ON answers(question_id);
CREATE UNIQUE INDEX idx_one_correct_answer ON answers(question_id) WHERE is_correct = 1;
