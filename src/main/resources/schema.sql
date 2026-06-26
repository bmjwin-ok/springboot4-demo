
CREATE TABLE IF NOT EXISTS DOG (
                                   id SERIAL PRIMARY KEY,
                                   name VARCHAR(255) NOT NULL,
                                   owner VARCHAR(255) NOT NULL,
                                   description TEXT
    );

INSERT INTO dog (id, name, owner, description) VALUES
                                            (1, 'Bella', 'Maggie', 'a golden Poodle known for being calm.'),
                                            (3, 'Buddy', 'Kitty', 'a grey Shih Tzu known for being protective.'),
                                            (5, 'Daisy', 'John', 'a spotted Poodle known for being affectionate.'),
                                            (45, 'Prancer', 'Bob', 'a demonic, neurotic, man hating, animal hating, children hating dogs that look like gremlins.'),
                                            (61, 'Penny', 'Lulu', 'a white Great Dane known for being protective.'),
                                            (63, 'Jasper', 'KiKi', 'a grey Shih Tzu known for being protective.'),
                                            (65, 'Ruby', 'MissWang', 'a white Great Dane known for being protective.'),
                                            (67, 'Cooper', 'Mike', 'a tan Boxer known for being affectionate.'),
                                            (69, 'Toby', 'Mike', 'a grey Doberman known for being playful.'),
                                            (71, 'Molly', 'Mike', 'a golden Chihuahua known for being curious.'),
                                            (73, 'Max', 'Mike', 'a brindle Dachshund known for being energetic.'),
                                            (87, 'Bailey', 'Mike', 'a tan Dachshund known for being playful.'),
                                            (89, 'Charlie', 'Mike', 'a black Bulldog known for being curious.'),
                                            (91, 'Willow', 'Mike', 'a brindle Great Dane known for being calm.'),
                                            (93, 'Duke', 'Mike', 'a white German Shepherd known for being friendly.'),
                                            (95, 'Mia', 'Mike', 'a grey Great Dane known for being loyal.'),
                                            (97, 'Rocky', 'Mike', 'a brown Chihuahua known for being protective.'),
                                            (101, 'Nala', 'Mike', 'a spotted German Shepherd known for being loyal.')
    ON CONFLICT (id) DO NOTHING;
