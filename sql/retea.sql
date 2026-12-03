-- crearea tabela users
CREATE TABLE users(
                      id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                      first_name VARCHAR NOT NULL,
                      last_name VARCHAR NOT NULL
);

GO

-- creare tabela friendships
CREATE TABLE friendships(
                            id1 BIGINT NOT NULL REFERENCES Users(id) ON DELETE CASCADE,
                            id2 BIGINT NOT NULL REFERENCES Users(id) ON DELETE CASCADE,
                            friends_from TIMESTAMP NOT NULL,
                            PRIMARY KEY (id1, id2),
                            CHECK (id1 < id2)
);

-- creare table friendRequests

CREATE TABLE friendRequests (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    from_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    to_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    status VARCHAR NOT NULL CHECK (status IN ('APPROVED', 'PENDING', 'REJECTED')),
    date TIMESTAMP NOT NULL,
    CHECK (from_id <> to_id)
);