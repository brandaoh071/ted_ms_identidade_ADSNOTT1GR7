INSERT INTO identidade.usuario (login, senha_hash, ativo)
VALUES ('colaborador', '$2a$10$TGXQsoEIrbO2DHe/qe36HutmiZLW4RMmAQDyqqNJFBvz50OaeBWMa', TRUE),
       ('discente', '$2a$10$wlscg5fepUaZqAW.6Fd1F.hxn17GS7o1mhvvKZDsH186yM1O9JDae', TRUE)
ON CONFLICT (login) DO NOTHING;

INSERT INTO identidade.usuario_perfil (usuario_id, perfil_id)
SELECT u.id, p.id
FROM identidade.usuario u
JOIN identidade.perfil p ON (u.login, p.nome) IN (('colaborador', 'COLABORADOR'), ('discente', 'USUARIO'))
ON CONFLICT DO NOTHING;
