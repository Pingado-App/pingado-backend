-- =====================================================================
--  V5 — Fala da curadoria com autor
--
--  A curadoria passa a mostrar, na home, uma fala curta entre aspas de
--  alguém: a equipe do Pingado ou um produtor de uma das fazendas.
--  texto_curador guarda a fala; autor_fala guarda quem disse
--  (vazio = "Equipe Pingado").
-- =====================================================================

ALTER TABLE curadoria ADD COLUMN autor_fala VARCHAR(80) NULL AFTER texto_curador;

UPDATE curadoria SET texto_curador = 'Café bom é o que faz a gente desacelerar.', autor_fala = 'Equipe Pingado', atualizado_em = NOW(6) WHERE mes_referencia = '2026-01';
UPDATE curadoria SET texto_curador = 'No carnaval a gente colhe de dia e dança de noite.', autor_fala = 'Seu Valdir, Sítio Pedra Grande', atualizado_em = NOW(6) WHERE mes_referencia = '2026-02';
UPDATE curadoria SET texto_curador = 'Café também tem mão de mulher, da muda até a xícara.', autor_fala = 'Dona Lurdes, Sítio Alto da Serra', atualizado_em = NOW(6) WHERE mes_referencia = '2026-03';
UPDATE curadoria SET texto_curador = 'Abril é quando o terreiro começa a ficar bonito.', autor_fala = 'Família Andrade, Fazenda Boa Vista', atualizado_em = NOW(6) WHERE mes_referencia = '2026-04';
UPDATE curadoria SET texto_curador = 'No frio o grão amadurece devagar, e isso vira doçura.', autor_fala = 'Família Teixeira, Sítio Vista Alegre', atualizado_em = NOW(6) WHERE mes_referencia = '2026-05';
UPDATE curadoria SET texto_curador = 'Aqui a colheita termina em festa, com fogueira e café no bule.', autor_fala = 'Família Rezende, Fazenda Chapadão', atualizado_em = NOW(6) WHERE mes_referencia = '2026-06';
UPDATE curadoria SET texto_curador = 'Cada microlote a gente prova antes de deixar sair do sítio.', autor_fala = 'Seu Ademir, Sítio Pico da Bandeira', atualizado_em = NOW(6) WHERE mes_referencia = '2026-07';
UPDATE curadoria SET texto_curador = 'São mais de cem safras no mesmo terreiro de pedra.', autor_fala = 'Família Prado, Fazenda Centenária', atualizado_em = NOW(6) WHERE mes_referencia = '2026-08';
UPDATE curadoria SET texto_curador = 'A florada dura poucos dias, mas perfuma o ano inteiro.', autor_fala = 'Equipe Pingado', atualizado_em = NOW(6) WHERE mes_referencia = '2026-09';
