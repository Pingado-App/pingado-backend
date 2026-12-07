-- =====================================================================
--  V4 — Catálogo real do Pingado
--
--  Troca os cafés fictícios da casa (Pingado Clássico, Mantiqueira Floral,
--  Cerrado Intenso, Chapada Honey, Pedra Grande Fermentado) pelos 27 cafés
--  das edições mensais do Pingado (janeiro a setembro de 2026), com origem,
--  torra e notas tiradas das etiquetas dos pacotes. Variedade, processo,
--  pontuação, altitude e preço são estimativas e podem ser ajustados pelo admin.
--
--  Os cafés da Fazenda Santa Rita (parceira) continuam como estão.
--
--  Os cafés antigos são INATIVADOS, não apagados: pedidos e caixas que já
--  apontam para eles continuam válidos.
-- =====================================================================

-- ------------------------------------------------------------ regiões novas
INSERT INTO regiao (nome, estado, descricao, altitude_media)
SELECT 'Matas de Minas', 'MG', 'Montanhas da Zona da Mata mineira, de pequenas propriedades familiares. Cafés doces, com acidez viva e notas de frutas e mel.', 1050
WHERE NOT EXISTS (SELECT 1 FROM regiao WHERE nome = 'Matas de Minas');

INSERT INTO regiao (nome, estado, descricao, altitude_media)
SELECT 'Caparaó', 'ES', 'Na divisa entre Espírito Santo e Minas, ao pé do Pico da Bandeira. Altitude, frio e microlotes premiados, florais e muito doces.', 1200
WHERE NOT EXISTS (SELECT 1 FROM regiao WHERE nome = 'Caparaó');

INSERT INTO regiao (nome, estado, descricao, altitude_media)
SELECT 'Alta Mogiana', 'SP', 'Planalto paulista na divisa com Minas, terra de fazendas centenárias e cafés achocolatados e de corpo redondo.', 1050
WHERE NOT EXISTS (SELECT 1 FROM regiao WHERE nome = 'Alta Mogiana');

SET @reg_sul_minas   = (SELECT id FROM regiao WHERE nome = 'Sul de Minas');
SET @reg_matas       = (SELECT id FROM regiao WHERE nome = 'Matas de Minas');
SET @reg_caparao     = (SELECT id FROM regiao WHERE nome = 'Caparaó');
SET @reg_alta_mogiana = (SELECT id FROM regiao WHERE nome = 'Alta Mogiana');

-- ------------------------------------------------------------ fazendas novas (da casa)
INSERT INTO fazenda (nome, slug, regiao_id, cidade, produtor, historia, ano_fundacao, foto_url, parceiro_id, status_parceria, percentual_comissao, criado_em)
SELECT 'Sítio Vista Alegre', 'sitio-vista-alegre', @reg_matas, 'Araponga', 'Família Teixeira',
       'Encosta íngreme, colheita no pano e secagem em terreiro suspenso. A família Teixeira cultiva café na Zona da Mata há três gerações.',
       1967, '/images/fazendas/vista-alegre.jpg', NULL, 'ATIVA', 0.00, NOW(6)
WHERE NOT EXISTS (SELECT 1 FROM fazenda WHERE slug = 'sitio-vista-alegre');

INSERT INTO fazenda (nome, slug, regiao_id, cidade, produtor, historia, ano_fundacao, foto_url, parceiro_id, status_parceria, percentual_comissao, criado_em)
SELECT 'Sítio Pico da Bandeira', 'sitio-pico-da-bandeira', @reg_caparao, 'Dores do Rio Preto', 'Seu Ademir e Dona Rosa',
       'A 1.350 metros, à sombra do Pico da Bandeira. Seu Ademir separa os microlotes por talhão e Dona Rosa cuida da secagem lenta.',
       1989, '/images/fazendas/pico-da-bandeira.jpg', NULL, 'ATIVA', 0.00, NOW(6)
WHERE NOT EXISTS (SELECT 1 FROM fazenda WHERE slug = 'sitio-pico-da-bandeira');

INSERT INTO fazenda (nome, slug, regiao_id, cidade, produtor, historia, ano_fundacao, foto_url, parceiro_id, status_parceria, percentual_comissao, criado_em)
SELECT 'Fazenda Centenária', 'fazenda-centenaria', @reg_alta_mogiana, 'Franca', 'Família Prado',
       'Fundada em 1921, atravessou mais de cem safras. O terreiro de pedra original ainda é usado na secagem dos melhores lotes.',
       1921, '/images/fazendas/centenaria.jpg', NULL, 'ATIVA', 0.00, NOW(6)
WHERE NOT EXISTS (SELECT 1 FROM fazenda WHERE slug = 'fazenda-centenaria');

SET @faz_boa_vista  = (SELECT id FROM fazenda WHERE slug = 'fazenda-boa-vista');
SET @faz_alto_serra = (SELECT id FROM fazenda WHERE slug = 'sitio-alto-da-serra');
SET @faz_chapadao   = (SELECT id FROM fazenda WHERE slug = 'fazenda-chapadao');
SET @faz_pedra      = (SELECT id FROM fazenda WHERE slug = 'sitio-pedra-grande');
SET @faz_matas      = (SELECT id FROM fazenda WHERE slug = 'sitio-vista-alegre');
SET @faz_caparao    = (SELECT id FROM fazenda WHERE slug = 'sitio-pico-da-bandeira');
SET @faz_centenaria = (SELECT id FROM fazenda WHERE slug = 'fazenda-centenaria');

-- ------------------------------------------------------------ notas sensoriais novas
INSERT IGNORE INTO nota_sensorial (nome, categoria) VALUES
('pêssego', 'FRUTADO'),
('maracujá', 'FRUTADO'),
('chá branco', 'FLORAL'),
('avelã', 'CASTANHAS'),
('baunilha', 'DOCE'),
('chocolate ao leite', 'CHOCOLATE'),
('flor de laranjeira', 'FLORAL'),
('chocolate branco', 'CHOCOLATE'),
('chocolate 70%', 'CHOCOLATE'),
('paçoca', 'CASTANHAS'),
('doce de leite', 'DOCE'),
('capim-limão', 'CITRICO'),
('limão siciliano', 'CITRICO');

-- ------------------------------------------------------------ cafés antigos da casa
-- Saem do catálogo, mas continuam no banco por causa dos pedidos já feitos.
UPDATE cafe SET status = 'INATIVO', atualizado_em = NOW(6)
WHERE slug IN ('pingado-classico', 'mantiqueira-floral', 'cerrado-intenso', 'chapada-honey', 'pedra-grande-fermentado');

-- A história da Boa Vista citava o "Clássico", que saiu do catálogo
UPDATE fazenda
SET historia = 'Fornecedora dos primeiros cafés do Pingado. Morro acima, terreiro de tijolo e um cuidado quase teimoso com a secagem: é daqui que vêm cafés como o Varanda, o Raízes e o Fogueira.',
    atualizado_em = NOW(6)
WHERE slug = 'fazenda-boa-vista';

-- Curadorias e destaques que usavam os cafés fictícios
DELETE FROM curadoria WHERE mes_referencia IN ('2026-11', '2026-12');

-- ------------------------------------------------------------ os 27 cafés do Pingado
INSERT INTO cafe (nome, slug, fazenda_id, variedade, processo, nivel_torra, pontuacao_sca, altitude, safra, descricao, preco_pacote, peso_gramas, estoque, docura, acidez, corpo, tipo, status, criado_em) VALUES
('Aurora', 'aurora', @faz_pedra, 'Catuaí Vermelho', 'HONEY', 'MEDIA', 86.0, 1200, '2026',
 'Para começar o ano com doçura: pêssego e maracujá maduros, com um final de mel que fica na boca.',
 64.90, 250, 80, 5, 3, 3, 'CASA', 'APROVADO', NOW(6)),
('Brisa', 'brisa', @faz_caparao, 'Catuaí Amarelo', 'LAVADO', 'CLARA', 86.5, 1150, '2026',
 'Leve e perfumado como uma manhã no Caparaó. Jasmim, chá branco e mel, numa xícara limpa e delicada.',
 66.90, 250, 80, 4, 4, 2, 'CASA', 'APROVADO', NOW(6)),
('Reserva do Vale', 'reserva-do-vale', @faz_alto_serra, 'Bourbon Amarelo', 'NATURAL', 'MEDIA_ESCURA', 84.5, 1250, '2026',
 'Encorpado e acolhedor: chocolate, caramelo e avelã. O café de fim de tarde da edição de janeiro.',
 62.90, 250, 80, 4, 2, 5, 'CASA', 'APROVADO', NOW(6)),
('Folia', 'folia', @faz_matas, 'Catuaí Vermelho', 'NATURAL', 'MEDIA', 84.5, 1050, '2026',
 'Café de carnaval: animado e doce, com laranja, rapadura e mel. Combina com o calor de fevereiro.',
 58.90, 250, 80, 4, 4, 3, 'CASA', 'APROVADO', NOW(6)),
('Horizonte', 'horizonte', @faz_pedra, 'Catuaí Amarelo', 'LAVADO', 'CLARA', 86.0, 1250, '2026',
 'Xícara clara e elegante, com pêssego, baunilha e chá branco. Brilha no coado.',
 66.90, 250, 80, 4, 4, 2, 'CASA', 'APROVADO', NOW(6)),
('Varanda', 'varanda', @faz_boa_vista, 'Mundo Novo', 'NATURAL', 'MEDIA', 84.0, 1100, '2026',
 'O café de varanda, de conversa sem pressa: chocolate ao leite, caramelo e castanhas.',
 56.90, 250, 80, 4, 2, 4, 'CASA', 'APROVADO', NOW(6)),
('Raízes — Edição Especial Mês da Mulher', 'raizes-edicao-especial', @faz_matas, 'Bourbon Amarelo', 'LAVADO', 'CLARA', 87.0, 1100, '2026',
 'Edição especial do Mês da Mulher, em homenagem às produtoras que mantêm o café vivo. Flor de laranjeira, mel e chá branco.',
 72.90, 250, 25, 4, 4, 2, 'CASA', 'APROVADO', NOW(6)),
('Raízes', 'raizes', @faz_boa_vista, 'Mundo Novo', 'NATURAL', 'MEDIA_ESCURA', 83.5, 1050, '2026',
 'De volta às raízes: chocolate amargo, castanhas e caramelo, num café firme para o dia a dia.',
 54.90, 250, 80, 3, 2, 5, 'CASA', 'APROVADO', NOW(6)),
('Sereno', 'sereno', @faz_alto_serra, 'Bourbon Vermelho', 'NATURAL', 'MEDIA', 85.0, 1300, '2026',
 'Calmo e redondo, como a serra no fim do dia. Chocolate, baunilha e nozes.',
 62.90, 250, 80, 4, 3, 4, 'CASA', 'APROVADO', NOW(6)),
('Brisa Suave', 'brisa-suave', @faz_alto_serra, 'Bourbon Amarelo', 'LAVADO', 'CLARA', 86.0, 1350, '2026',
 'Delicado e doce: baunilha, mel e chocolate branco. Uma porta de entrada gentil para cafés claros.',
 66.90, 250, 80, 5, 3, 2, 'CASA', 'APROVADO', NOW(6)),
('Cacau', 'cacau', @faz_alto_serra, 'Catuaí Vermelho', 'NATURAL', 'MEDIA_ESCURA', 84.0, 1250, '2026',
 'Para quem ama chocolate: cacau 70%, avelã e caramelo, com corpo denso. Ótimo no espresso e com leite.',
 62.90, 250, 80, 3, 2, 5, 'CASA', 'APROVADO', NOW(6)),
('Colheita', 'colheita', @faz_boa_vista, 'Catuaí Amarelo', 'NATURAL', 'MEDIA', 84.5, 1100, '2026',
 'O sabor do começo da colheita no Sul de Minas: rapadura, castanhas e chocolate.',
 56.90, 250, 80, 4, 2, 4, 'CASA', 'APROVADO', NOW(6)),
('Colheita Dourada', 'colheita-dourada', @faz_pedra, 'Catuaí Amarelo', 'HONEY', 'CLARA', 86.5, 1200, '2026',
 'Dourado como o grão no terreiro: mel, frutas amarelas e baunilha.',
 68.90, 250, 80, 5, 3, 3, 'CASA', 'APROVADO', NOW(6)),
('Outono Brasileiro', 'outono-brasileiro', @faz_boa_vista, 'Mundo Novo', 'NATURAL', 'MEDIA', 84.0, 1050, '2026',
 'Aconchegante como o outono: chocolate, castanhas e rapadura.',
 56.90, 250, 80, 4, 2, 4, 'CASA', 'APROVADO', NOW(6)),
('Serra Neblina', 'serra-neblina', @faz_alto_serra, 'Bourbon Vermelho', 'NATURAL', 'MEDIA_CLARA', 85.5, 1300, '2026',
 'Nascido no frio da serra: caramelo, cacau e mel, doce e equilibrado.',
 64.90, 250, 80, 4, 3, 3, 'CASA', 'APROVADO', NOW(6)),
('Arraiá Brasileiro', 'arraia-brasileiro', @faz_chapadao, 'Mundo Novo', 'NATURAL', 'MEDIA', 83.5, 1000, '2026',
 'O café da festa junina: paçoca, doce de leite e castanhas. Doce de quermesse em forma de café.',
 56.90, 250, 80, 5, 2, 4, 'CASA', 'APROVADO', NOW(6)),
('Fogueira', 'fogueira', @faz_boa_vista, 'Catuaí Vermelho', 'NATURAL', 'MEDIA_ESCURA', 84.0, 1050, '2026',
 'Intenso e quentinho, para as noites frias de junho: chocolate amargo, canela e rapadura.',
 58.90, 250, 80, 3, 2, 5, 'CASA', 'APROVADO', NOW(6)),
('Serra Fria', 'serra-fria', @faz_alto_serra, 'Bourbon Amarelo', 'NATURAL', 'MEDIA_CLARA', 85.5, 1350, '2026',
 'Café de montanha no inverno: caramelo, avelã e mel.',
 64.90, 250, 80, 4, 3, 3, 'CASA', 'APROVADO', NOW(6)),
('Vale das Flores', 'vale-das-flores', @faz_boa_vista, 'Bourbon Amarelo', 'LAVADO', 'CLARA', 86.0, 1150, '2026',
 'Floral e delicado: jasmim, mel, pêssego e chá branco.',
 66.90, 250, 80, 4, 4, 2, 'CASA', 'APROVADO', NOW(6)),
('Reserva Especial', 'reserva-especial', @faz_alto_serra, 'Bourbon Vermelho', 'NATURAL', 'MEDIA', 86.0, 1300, '2026',
 'Um lote reservado da Mantiqueira: chocolate, caramelo e avelã, com corpo aveludado.',
 72.90, 250, 80, 4, 3, 4, 'CASA', 'APROVADO', NOW(6)),
('Microlote Caparaó', 'microlote-caparao', @faz_caparao, 'Catuaí Amarelo', 'NATURAL', 'MEDIA_CLARA', 88.0, 1350, '2026',
 'Microlote colhido a 1.350 m no Caparaó: flor de laranjeira, mel, frutas amarelas e chocolate ao leite, com final doce.',
 84.90, 250, 25, 5, 4, 3, 'CASA', 'APROVADO', NOW(6)),
('Aurora da Serra', 'aurora-da-serra', @faz_alto_serra, 'Bourbon Amarelo', 'LAVADO', 'CLARA', 86.5, 1350, '2026',
 'O primeiro sol na Mantiqueira: jasmim, mel e chá branco.',
 68.90, 250, 80, 4, 4, 2, 'CASA', 'APROVADO', NOW(6)),
('Fazenda Centenária', 'fazenda-centenaria', @faz_centenaria, 'Mundo Novo', 'NATURAL', 'MEDIA_CLARA', 85.0, 1050, '2026',
 'De uma fazenda com mais de cem anos na Alta Mogiana: mel, castanhas e cacau.',
 64.90, 250, 80, 4, 3, 4, 'CASA', 'APROVADO', NOW(6)),
('Legado', 'legado', @faz_matas, 'Catuaí Vermelho', 'NATURAL', 'MEDIA', 85.0, 1100, '2026',
 'Encorpado e doce, com final longo de chocolate. Um café para tomar devagar, do jeito que se fazia na fazenda.',
 62.90, 250, 80, 4, 2, 4, 'CASA', 'APROVADO', NOW(6)),
('Florada', 'florada', @faz_matas, 'Bourbon Amarelo', 'LAVADO', 'CLARA', 86.5, 1100, '2026',
 'A florada do cafezal em xícara: jasmim, mel e chá branco. Leve e perfumado.',
 66.90, 250, 80, 4, 4, 2, 'CASA', 'APROVADO', NOW(6)),
('Horizonte Claro', 'horizonte-claro', @faz_alto_serra, 'Bourbon Vermelho', 'LAVADO', 'MEDIA', 85.5, 1300, '2026',
 'Equilibrado e luminoso: caramelo, pêssego e baunilha.',
 64.90, 250, 80, 4, 3, 3, 'CASA', 'APROVADO', NOW(6)),
('Primavera Brasileira', 'primavera-brasileira', @faz_pedra, 'Catuaí Amarelo', 'HONEY', 'MEDIA_CLARA', 87.0, 1250, '2026',
 'Fresco e cítrico, para a chegada da primavera: capim-limão, mel e limão siciliano.',
 68.90, 250, 80, 4, 4, 2, 'CASA', 'APROVADO', NOW(6));

-- Notas de cada café
INSERT INTO cafe_nota_sensorial (cafe_id, nota_sensorial_id)
SELECT c.id, n.id FROM cafe c JOIN nota_sensorial n ON n.nome IN ('pêssego', 'maracujá', 'mel') WHERE c.slug = 'aurora'
UNION ALL SELECT c.id, n.id FROM cafe c JOIN nota_sensorial n ON n.nome IN ('jasmim', 'chá branco', 'mel') WHERE c.slug = 'brisa'
UNION ALL SELECT c.id, n.id FROM cafe c JOIN nota_sensorial n ON n.nome IN ('chocolate', 'caramelo', 'avelã') WHERE c.slug = 'reserva-do-vale'
UNION ALL SELECT c.id, n.id FROM cafe c JOIN nota_sensorial n ON n.nome IN ('laranja', 'rapadura', 'mel') WHERE c.slug = 'folia'
UNION ALL SELECT c.id, n.id FROM cafe c JOIN nota_sensorial n ON n.nome IN ('pêssego', 'baunilha', 'chá branco') WHERE c.slug = 'horizonte'
UNION ALL SELECT c.id, n.id FROM cafe c JOIN nota_sensorial n ON n.nome IN ('chocolate ao leite', 'caramelo', 'castanhas') WHERE c.slug = 'varanda'
UNION ALL SELECT c.id, n.id FROM cafe c JOIN nota_sensorial n ON n.nome IN ('flor de laranjeira', 'mel', 'chá branco') WHERE c.slug = 'raizes-edicao-especial'
UNION ALL SELECT c.id, n.id FROM cafe c JOIN nota_sensorial n ON n.nome IN ('chocolate amargo', 'castanhas', 'caramelo') WHERE c.slug = 'raizes'
UNION ALL SELECT c.id, n.id FROM cafe c JOIN nota_sensorial n ON n.nome IN ('chocolate', 'baunilha', 'nozes') WHERE c.slug = 'sereno'
UNION ALL SELECT c.id, n.id FROM cafe c JOIN nota_sensorial n ON n.nome IN ('baunilha', 'mel', 'chocolate branco') WHERE c.slug = 'brisa-suave'
UNION ALL SELECT c.id, n.id FROM cafe c JOIN nota_sensorial n ON n.nome IN ('chocolate 70%', 'avelã', 'caramelo') WHERE c.slug = 'cacau'
UNION ALL SELECT c.id, n.id FROM cafe c JOIN nota_sensorial n ON n.nome IN ('rapadura', 'castanhas', 'chocolate') WHERE c.slug = 'colheita'
UNION ALL SELECT c.id, n.id FROM cafe c JOIN nota_sensorial n ON n.nome IN ('mel', 'frutas amarelas', 'baunilha') WHERE c.slug = 'colheita-dourada'
UNION ALL SELECT c.id, n.id FROM cafe c JOIN nota_sensorial n ON n.nome IN ('chocolate', 'castanhas', 'rapadura') WHERE c.slug = 'outono-brasileiro'
UNION ALL SELECT c.id, n.id FROM cafe c JOIN nota_sensorial n ON n.nome IN ('caramelo', 'cacau', 'mel') WHERE c.slug = 'serra-neblina'
UNION ALL SELECT c.id, n.id FROM cafe c JOIN nota_sensorial n ON n.nome IN ('paçoca', 'doce de leite', 'castanhas') WHERE c.slug = 'arraia-brasileiro'
UNION ALL SELECT c.id, n.id FROM cafe c JOIN nota_sensorial n ON n.nome IN ('chocolate amargo', 'canela', 'rapadura') WHERE c.slug = 'fogueira'
UNION ALL SELECT c.id, n.id FROM cafe c JOIN nota_sensorial n ON n.nome IN ('caramelo', 'avelã', 'mel') WHERE c.slug = 'serra-fria'
UNION ALL SELECT c.id, n.id FROM cafe c JOIN nota_sensorial n ON n.nome IN ('jasmim', 'mel', 'pêssego', 'chá branco') WHERE c.slug = 'vale-das-flores'
UNION ALL SELECT c.id, n.id FROM cafe c JOIN nota_sensorial n ON n.nome IN ('chocolate', 'caramelo', 'avelã') WHERE c.slug = 'reserva-especial'
UNION ALL SELECT c.id, n.id FROM cafe c JOIN nota_sensorial n ON n.nome IN ('flor de laranjeira', 'mel', 'frutas amarelas', 'chocolate ao leite') WHERE c.slug = 'microlote-caparao'
UNION ALL SELECT c.id, n.id FROM cafe c JOIN nota_sensorial n ON n.nome IN ('jasmim', 'mel', 'chá branco') WHERE c.slug = 'aurora-da-serra'
UNION ALL SELECT c.id, n.id FROM cafe c JOIN nota_sensorial n ON n.nome IN ('mel', 'castanhas', 'cacau') WHERE c.slug = 'fazenda-centenaria'
UNION ALL SELECT c.id, n.id FROM cafe c JOIN nota_sensorial n ON n.nome IN ('chocolate', 'caramelo', 'nozes') WHERE c.slug = 'legado'
UNION ALL SELECT c.id, n.id FROM cafe c JOIN nota_sensorial n ON n.nome IN ('jasmim', 'mel', 'chá branco') WHERE c.slug = 'florada'
UNION ALL SELECT c.id, n.id FROM cafe c JOIN nota_sensorial n ON n.nome IN ('caramelo', 'pêssego', 'baunilha') WHERE c.slug = 'horizonte-claro'
UNION ALL SELECT c.id, n.id FROM cafe c JOIN nota_sensorial n ON n.nome IN ('capim-limão', 'mel', 'limão siciliano') WHERE c.slug = 'primavera-brasileira';

-- Fotos dos pacotes (arquivos em /public/images/cafes no front)
INSERT INTO cafe_foto (cafe_id, ordem, url)
SELECT id, 0, '/images/cafes/aurora.webp' FROM cafe WHERE slug = 'aurora'
UNION ALL SELECT id, 0, '/images/cafes/brisa.webp' FROM cafe WHERE slug = 'brisa'
UNION ALL SELECT id, 0, '/images/cafes/reserva-do-vale.webp' FROM cafe WHERE slug = 'reserva-do-vale'
UNION ALL SELECT id, 0, '/images/cafes/folia.webp' FROM cafe WHERE slug = 'folia'
UNION ALL SELECT id, 0, '/images/cafes/horizonte.webp' FROM cafe WHERE slug = 'horizonte'
UNION ALL SELECT id, 0, '/images/cafes/varanda.webp' FROM cafe WHERE slug = 'varanda'
UNION ALL SELECT id, 0, '/images/cafes/raizes-edicao-especial.webp' FROM cafe WHERE slug = 'raizes-edicao-especial'
UNION ALL SELECT id, 0, '/images/cafes/raizes.webp' FROM cafe WHERE slug = 'raizes'
UNION ALL SELECT id, 0, '/images/cafes/sereno.webp' FROM cafe WHERE slug = 'sereno'
UNION ALL SELECT id, 0, '/images/cafes/brisa-suave.webp' FROM cafe WHERE slug = 'brisa-suave'
UNION ALL SELECT id, 0, '/images/cafes/cacau.webp' FROM cafe WHERE slug = 'cacau'
UNION ALL SELECT id, 0, '/images/cafes/colheita.webp' FROM cafe WHERE slug = 'colheita'
UNION ALL SELECT id, 0, '/images/cafes/colheita-dourada.webp' FROM cafe WHERE slug = 'colheita-dourada'
UNION ALL SELECT id, 0, '/images/cafes/outono-brasileiro.webp' FROM cafe WHERE slug = 'outono-brasileiro'
UNION ALL SELECT id, 0, '/images/cafes/serra-neblina.webp' FROM cafe WHERE slug = 'serra-neblina'
UNION ALL SELECT id, 0, '/images/cafes/arraia-brasileiro.webp' FROM cafe WHERE slug = 'arraia-brasileiro'
UNION ALL SELECT id, 0, '/images/cafes/fogueira.webp' FROM cafe WHERE slug = 'fogueira'
UNION ALL SELECT id, 0, '/images/cafes/serra-fria.webp' FROM cafe WHERE slug = 'serra-fria'
UNION ALL SELECT id, 0, '/images/cafes/vale-das-flores.webp' FROM cafe WHERE slug = 'vale-das-flores'
UNION ALL SELECT id, 0, '/images/cafes/reserva-especial.webp' FROM cafe WHERE slug = 'reserva-especial'
UNION ALL SELECT id, 0, '/images/cafes/microlote-caparao.webp' FROM cafe WHERE slug = 'microlote-caparao'
UNION ALL SELECT id, 0, '/images/cafes/aurora-da-serra.webp' FROM cafe WHERE slug = 'aurora-da-serra'
UNION ALL SELECT id, 0, '/images/cafes/fazenda-centenaria.webp' FROM cafe WHERE slug = 'fazenda-centenaria'
UNION ALL SELECT id, 0, '/images/cafes/legado.webp' FROM cafe WHERE slug = 'legado'
UNION ALL SELECT id, 0, '/images/cafes/florada.webp' FROM cafe WHERE slug = 'florada'
UNION ALL SELECT id, 0, '/images/cafes/horizonte-claro.webp' FROM cafe WHERE slug = 'horizonte-claro'
UNION ALL SELECT id, 0, '/images/cafes/primavera-brasileira.webp' FROM cafe WHERE slug = 'primavera-brasileira';

-- ------------------------------------------------------------ curadorias (edições de janeiro a setembro)
INSERT INTO curadoria (mes_referencia, tema, texto_curador, imagem_capa_url, status, publicada_em, criado_em) VALUES
('2026-01', 'Para começar o ano',
 'Janeiro pede cafés que acordam devagar. Do frutado da Chapada ao perfumado do Caparaó, terminando no aconchego da Mantiqueira: três jeitos de abrir o ano com uma boa xícara.',
 NULL, 'PUBLICADA', '2026-01-01 08:00:00', NOW(6)),
('2026-02', 'Café de carnaval',
 'Fevereiro é festa. Escolhemos um café animado e cítrico para o bloco, um claro e elegante para a ressaca e um café de varanda para quando a folia acabar.',
 NULL, 'PUBLICADA', '2026-02-01 08:00:00', NOW(6)),
('2026-03', 'Raízes',
 'Em março, voltamos às raízes. Nossa edição especial do Mês da Mulher homenageia as produtoras que mantêm o café vivo, ao lado de um clássico firme do Sul de Minas e de um café sereno da serra.',
 NULL, 'PUBLICADA', '2026-03-01 08:00:00', NOW(6)),
('2026-04', 'Do suave ao intenso',
 'Abril é mês de colheita começando. Montamos uma escada de sabores: do suave e doce ao cacau intenso, passando pelo gosto do terreiro.',
 NULL, 'PUBLICADA', '2026-04-01 08:00:00', NOW(6)),
('2026-05', 'Outono brasileiro',
 'O outono traz dias mais curtos e cafés mais aconchegantes. Mel e frutas amarelas da Bahia, chocolate do Sul de Minas e o doce frio da serra.',
 NULL, 'PUBLICADA', '2026-05-01 08:00:00', NOW(6)),
('2026-06', 'Festa junina',
 'Junho tem arraiá, fogueira e serra fria. Três cafés que lembram doce de quermesse, noite de festa e manhã gelada na montanha.',
 NULL, 'PUBLICADA', '2026-06-01 08:00:00', NOW(6)),
('2026-07', 'Microlotes de inverno',
 'Em julho, buscamos lotes pequenos e especiais: um café floral do Sul de Minas, uma reserva da Mantiqueira e um microlote premiado do Caparaó.',
 NULL, 'PUBLICADA', '2026-07-01 08:00:00', NOW(6)),
('2026-08', 'Legado',
 'Agosto é sobre quem veio antes. Uma fazenda centenária da Alta Mogiana, o primeiro sol na Mantiqueira e o Legado, um café para tomar devagar.',
 NULL, 'PUBLICADA', '2026-08-01 08:00:00', NOW(6)),
('2026-09', 'Primavera',
 'Setembro traz a florada dos cafezais. Três cafés claros e perfumados para receber a primavera.',
 NULL, 'PUBLICADA', '2026-09-01 08:00:00', NOW(6));

INSERT INTO curadoria_cafe (curadoria_id, cafe_id, ordem)
SELECT cu.id, ca.id, 1 FROM curadoria cu JOIN cafe ca ON ca.slug = 'aurora' WHERE cu.mes_referencia = '2026-01'
UNION ALL SELECT cu.id, ca.id, 2 FROM curadoria cu JOIN cafe ca ON ca.slug = 'brisa' WHERE cu.mes_referencia = '2026-01'
UNION ALL SELECT cu.id, ca.id, 3 FROM curadoria cu JOIN cafe ca ON ca.slug = 'reserva-do-vale' WHERE cu.mes_referencia = '2026-01'
UNION ALL SELECT cu.id, ca.id, 1 FROM curadoria cu JOIN cafe ca ON ca.slug = 'folia' WHERE cu.mes_referencia = '2026-02'
UNION ALL SELECT cu.id, ca.id, 2 FROM curadoria cu JOIN cafe ca ON ca.slug = 'horizonte' WHERE cu.mes_referencia = '2026-02'
UNION ALL SELECT cu.id, ca.id, 3 FROM curadoria cu JOIN cafe ca ON ca.slug = 'varanda' WHERE cu.mes_referencia = '2026-02'
UNION ALL SELECT cu.id, ca.id, 1 FROM curadoria cu JOIN cafe ca ON ca.slug = 'raizes-edicao-especial' WHERE cu.mes_referencia = '2026-03'
UNION ALL SELECT cu.id, ca.id, 2 FROM curadoria cu JOIN cafe ca ON ca.slug = 'raizes' WHERE cu.mes_referencia = '2026-03'
UNION ALL SELECT cu.id, ca.id, 3 FROM curadoria cu JOIN cafe ca ON ca.slug = 'sereno' WHERE cu.mes_referencia = '2026-03'
UNION ALL SELECT cu.id, ca.id, 1 FROM curadoria cu JOIN cafe ca ON ca.slug = 'brisa-suave' WHERE cu.mes_referencia = '2026-04'
UNION ALL SELECT cu.id, ca.id, 2 FROM curadoria cu JOIN cafe ca ON ca.slug = 'cacau' WHERE cu.mes_referencia = '2026-04'
UNION ALL SELECT cu.id, ca.id, 3 FROM curadoria cu JOIN cafe ca ON ca.slug = 'colheita' WHERE cu.mes_referencia = '2026-04'
UNION ALL SELECT cu.id, ca.id, 1 FROM curadoria cu JOIN cafe ca ON ca.slug = 'colheita-dourada' WHERE cu.mes_referencia = '2026-05'
UNION ALL SELECT cu.id, ca.id, 2 FROM curadoria cu JOIN cafe ca ON ca.slug = 'outono-brasileiro' WHERE cu.mes_referencia = '2026-05'
UNION ALL SELECT cu.id, ca.id, 3 FROM curadoria cu JOIN cafe ca ON ca.slug = 'serra-neblina' WHERE cu.mes_referencia = '2026-05'
UNION ALL SELECT cu.id, ca.id, 1 FROM curadoria cu JOIN cafe ca ON ca.slug = 'arraia-brasileiro' WHERE cu.mes_referencia = '2026-06'
UNION ALL SELECT cu.id, ca.id, 2 FROM curadoria cu JOIN cafe ca ON ca.slug = 'fogueira' WHERE cu.mes_referencia = '2026-06'
UNION ALL SELECT cu.id, ca.id, 3 FROM curadoria cu JOIN cafe ca ON ca.slug = 'serra-fria' WHERE cu.mes_referencia = '2026-06'
UNION ALL SELECT cu.id, ca.id, 1 FROM curadoria cu JOIN cafe ca ON ca.slug = 'vale-das-flores' WHERE cu.mes_referencia = '2026-07'
UNION ALL SELECT cu.id, ca.id, 2 FROM curadoria cu JOIN cafe ca ON ca.slug = 'reserva-especial' WHERE cu.mes_referencia = '2026-07'
UNION ALL SELECT cu.id, ca.id, 3 FROM curadoria cu JOIN cafe ca ON ca.slug = 'microlote-caparao' WHERE cu.mes_referencia = '2026-07'
UNION ALL SELECT cu.id, ca.id, 1 FROM curadoria cu JOIN cafe ca ON ca.slug = 'aurora-da-serra' WHERE cu.mes_referencia = '2026-08'
UNION ALL SELECT cu.id, ca.id, 2 FROM curadoria cu JOIN cafe ca ON ca.slug = 'fazenda-centenaria' WHERE cu.mes_referencia = '2026-08'
UNION ALL SELECT cu.id, ca.id, 3 FROM curadoria cu JOIN cafe ca ON ca.slug = 'legado' WHERE cu.mes_referencia = '2026-08'
UNION ALL SELECT cu.id, ca.id, 1 FROM curadoria cu JOIN cafe ca ON ca.slug = 'florada' WHERE cu.mes_referencia = '2026-09'
UNION ALL SELECT cu.id, ca.id, 2 FROM curadoria cu JOIN cafe ca ON ca.slug = 'horizonte-claro' WHERE cu.mes_referencia = '2026-09'
UNION ALL SELECT cu.id, ca.id, 3 FROM curadoria cu JOIN cafe ca ON ca.slug = 'primavera-brasileira' WHERE cu.mes_referencia = '2026-09';

-- ------------------------------------------------------------ café da semana
-- Troca os destaques que usavam cafés fictícios (o da Santa Rita continua).
UPDATE cafe_da_semana
SET cafe_id = (SELECT id FROM cafe WHERE slug = 'varanda'),
    texto_destaque = 'O café de varanda, de conversa sem pressa: chocolate ao leite, caramelo e castanhas.'
WHERE semana_inicio = '2026-11-23';

UPDATE cafe_da_semana
SET cafe_id = (SELECT id FROM cafe WHERE slug = 'legado'),
    texto_destaque = 'Encorpado e doce, com final longo de chocolate. Um café para tomar devagar.'
WHERE semana_inicio = '2026-12-07';
