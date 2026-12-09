INSERT INTO categories (name, description, color, icon) VALUES
                                                            ('Здоровье', 'Сон, питание, спорт и самочувствие', '#22c55e', 'heart'),
                                                            ('Обучение', 'Курсы, книги и практика', '#3b82f6', 'book'),
                                                            ('Карьера', 'Профессиональные цели и навыки', '#8b5cf6', 'briefcase'),
                                                            ('Творчество', 'Хобби и творческие проекты', '#f59e0b', 'palette'),
                                                            ('Финансы', 'Бюджет и накопления', '#14b8a6', 'wallet')
ON CONFLICT (name) DO NOTHING;
