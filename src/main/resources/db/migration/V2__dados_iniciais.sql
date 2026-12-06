-- =====================================================================
--  V2 — Dados iniciais (100% fictícios, para estudo)
--
--  Deixa o front com conteúdo desde o primeiro dia: regiões, notas
--  sensoriais, fazendas da casa, a parceira Fazenda Santa Rita, cafés,
--  curadorias de novembro e dezembro/2026 e o café da semana.
--
--  Usuário parceiro de teste:  santarita@pingado.dev / Parceiro@123
--  (o ADMIN é criado pela aplicação a partir das variáveis de ambiente)
--
--  Os ids são buscados por nome/slug em variáveis (@...), em vez de
--  números fixos, porque alguns MySQL gerenciados não incrementam de 1 em 1.
-- =====================================================================

-- ------------------------------------------------------------ regiões
INSERT INTO regiao (nome, estado, descricao, altitude_media) VALUES
('Norte do Paraná', 'PR', 'Já foi a maior região cafeeira do mundo, até a geada negra de 1975. Hoje renasce com cafés especiais de famílias que nunca deixaram a terra.', 700),
('Sul de Minas', 'MG', 'A maior região produtora do Brasil. Clima ameno e montanhas que rendem cafés doces e equilibrados.', 950),
('Mantiqueira de Minas', 'MG', 'Serra alta e fria, com microlotes premiados e cafés de acidez delicada e notas florais.', 1200),
('Cerrado Mineiro', 'MG', 'Estações bem definidas e colheita mecanizada. Primeira denominação de origem de café do Brasil.', 1000),
('Chapada Diamantina', 'BA', 'Altitude no meio do sertão baiano. Cafés exóticos, frutados e cada vez mais premiados.', 1100),
('Mogiana', 'SP', 'Tradição paulista entre São Paulo e Minas, com cafés encorpados e achocolatados.', 1000),
('Montanhas do Espírito Santo', 'ES', 'Pequenas propriedades familiares em altitude, com cafés frutados e de boa acidez.', 950);

SET @reg_parana     = (SELECT id FROM regiao WHERE nome = 'Norte do Paraná');
SET @reg_sul_minas  = (SELECT id FROM regiao WHERE nome = 'Sul de Minas');
SET @reg_mantiqueira = (SELECT id FROM regiao WHERE nome = 'Mantiqueira de Minas');
SET @reg_cerrado    = (SELECT id FROM regiao WHERE nome = 'Cerrado Mineiro');
SET @reg_chapada    = (SELECT id FROM regiao WHERE nome = 'Chapada Diamantina');

-- ------------------------------------------------------------ notas sensoriais
INSERT INTO nota_sensorial (nome, categoria) VALUES
('chocolate', 'CHOCOLATE'), ('chocolate amargo', 'CHOCOLATE'), ('cacau', 'CHOCOLATE'),
('caramelo', 'DOCE'), ('mel', 'DOCE'), ('rapadura', 'DOCE'), ('açúcar mascavo', 'DOCE'),
('frutas vermelhas', 'FRUTADO'), ('frutas amarelas', 'FRUTADO'), ('frutas secas', 'FRUTADO'),
('frutas tropicais', 'FRUTADO'), ('ameixa', 'FRUTADO'),
('laranja', 'CITRICO'), ('limão', 'CITRICO'),
('jasmim', 'FLORAL'), ('floral', 'FLORAL'),
('castanhas', 'CASTANHAS'), ('nozes', 'CASTANHAS'), ('amêndoas', 'CASTANHAS'),
('canela', 'ESPECIARIA'), ('cravo', 'ESPECIARIA'),
('vinho', 'OUTRO');

-- ------------------------------------------------------------ parceiro de teste
-- Senha: Parceiro@123 (hash BCrypt)
INSERT INTO usuario (nome, email, senha, telefone, perfil, ativo, criado_em) VALUES
('Helena Moretti', 'santarita@pingado.dev', '$2a$10$wEZmtzgytOTI5LW6EDQZfeQlmmlfPcQeE8o9agcGhXa3Xh9SIn8Q.', '43999990001', 'PARCEIRO', TRUE, NOW(6));

SET @parceiro_santa_rita = (SELECT id FROM usuario WHERE email = 'santarita@pingado.dev');

-- ------------------------------------------------------------ fazendas
INSERT INTO fazenda (nome, slug, regiao_id, cidade, produtor, historia, ano_fundacao, foto_url, parceiro_id, status_parceria, percentual_comissao, criado_em) VALUES
('Fazenda Santa Rita', 'fazenda-santa-rita', @reg_parana, 'Cornélio Procópio', 'Família Moretti',
 'Há 40 anos, a mesma terra. Em julho de 1975, a geada negra queimou em uma única noite os cafezais do norte do Paraná, e a maioria das famílias trocou o café por outras culturas. Os Moretti ficaram. Em 1986, replantaram as primeiras mudas no mesmo chão em que o avô havia perdido tudo. Hoje, a segunda e a terceira geração cuidam de lotes pequenos, colhidos à mão, que contam essa história de teimosia e recomeço em cada xícara.',
 1986, '/images/fazendas/santa-rita.jpg', @parceiro_santa_rita, 'ATIVA', 20.00, NOW(6)),
('Fazenda Boa Vista', 'fazenda-boa-vista', @reg_sul_minas, 'Carmo de Minas', 'Família Andrade',
 'Fornecedora do café que deu origem ao Pingado. Morro acima, terreiro de tijolo e um cuidado quase teimoso com a secagem: é daqui que vem o nosso Clássico.',
 1952, '/images/fazendas/boa-vista.jpg', NULL, 'ATIVA', 0.00, NOW(6)),
('Sítio Alto da Serra', 'sitio-alto-da-serra', @reg_mantiqueira, 'Cristina', 'Dona Lurdes e filhos',
 'Três hectares a mais de 1.300 metros. Dona Lurdes separa os lotes por talhão e prova cada um antes de liberar para a torra.',
 1978, '/images/fazendas/alto-da-serra.jpg', NULL, 'ATIVA', 0.00, NOW(6)),
('Fazenda Chapadão', 'fazenda-chapadao', @reg_cerrado, 'Patrocínio', 'Família Rezende',
 'No Cerrado Mineiro, o sol firme da colheita seca o café por igual e rende xícaras encorpadas, perfeitas para o dia a dia.',
 1981, '/images/fazendas/chapadao.jpg', NULL, 'ATIVA', 0.00, NOW(6)),
('Sítio Pedra Grande', 'sitio-pedra-grande', @reg_chapada, 'Piatã', 'Seu Valdir',
 'Em Piatã, uma das cidades mais altas da Bahia, Seu Valdir testa processos novos a cada safra: honey, fermentações longas e secagem na sombra.',
 1998, '/images/fazendas/pedra-grande.jpg', NULL, 'ATIVA', 0.00, NOW(6));

SET @faz_santa_rita = (SELECT id FROM fazenda WHERE slug = 'fazenda-santa-rita');
SET @faz_boa_vista  = (SELECT id FROM fazenda WHERE slug = 'fazenda-boa-vista');
SET @faz_alto_serra = (SELECT id FROM fazenda WHERE slug = 'sitio-alto-da-serra');
SET @faz_chapadao   = (SELECT id FROM fazenda WHERE slug = 'fazenda-chapadao');
SET @faz_pedra      = (SELECT id FROM fazenda WHERE slug = 'sitio-pedra-grande');

-- ------------------------------------------------------------ cafés
INSERT INTO cafe (nome, slug, fazenda_id, variedade, processo, nivel_torra, pontuacao_sca, altitude, safra, descricao, preco_pacote, peso_gramas, estoque, docura, acidez, corpo, tipo, status, criado_em) VALUES
('Pingado Clássico', 'pingado-classico', @faz_boa_vista, 'Catuaí Amarelo', 'NATURAL', 'MEDIA', 84.0, 1100, '2025',
 'O café que começou tudo. Doce, redondo e sem susto: chocolate ao leite, caramelo e um final de castanhas. Perfeito para quem está saindo do café de mercado.',
 54.90, 250, 120, 4, 2, 4, 'CASA', 'APROVADO', NOW(6)),
('Mantiqueira Floral', 'mantiqueira-floral', @faz_alto_serra, 'Bourbon Amarelo', 'LAVADO', 'CLARA', 86.5, 1350, '2025',
 'Xícara limpa e perfumada. Jasmim no aroma, frutas amarelas e um final de mel. Brilha no coado.',
 69.90, 250, 60, 4, 4, 2, 'CASA', 'APROVADO', NOW(6)),
('Cerrado Intenso', 'cerrado-intenso', @faz_chapadao, 'Mundo Novo', 'NATURAL', 'MEDIA_ESCURA', 82.5, 1000, '2025',
 'Encorpado e marcante, com chocolate amargo, nozes e rapadura. Excelente no espresso e com leite.',
 49.90, 250, 150, 3, 2, 5, 'CASA', 'APROVADO', NOW(6)),
('Chapada Honey', 'chapada-honey', @faz_pedra, 'Catuaí Vermelho', 'HONEY', 'MEDIA', 87.0, 1200, '2025',
 'O processo honey deixa parte da mucilagem no grão: o resultado é muito doce, com frutas vermelhas, mel e um toque de laranja.',
 74.90, 250, 45, 5, 3, 3, 'CASA', 'APROVADO', NOW(6)),
('Pedra Grande Fermentado', 'pedra-grande-fermentado', @faz_pedra, 'Catuaí Amarelo', 'FERMENTADO', 'CLARA', 89.0, 1250, '2025',
 'Microlote experimental com fermentação longa. Frutas tropicais, notas de vinho e cacau. Para quem quer se surpreender.',
 98.90, 250, 20, 4, 5, 3, 'CASA', 'APROVADO', NOW(6)),
('Santa Rita Bourbon Vermelho', 'fazenda-santa-rita-bourbon-vermelho', @faz_santa_rita, 'Bourbon Vermelho', 'NATURAL', 'MEDIA', 85.5, 750, '2025',
 'O café da família Moretti. Chocolate ao leite, caramelo e frutas secas, com corpo aveludado. Gosto de casa de vó, do jeito que o norte do Paraná faz.',
 62.90, 250, 80, 4, 3, 4, 'PARCEIRO', 'APROVADO', NOW(6)),
('Santa Rita IAPAR 59', 'fazenda-santa-rita-iapar-59', @faz_santa_rita, 'IAPAR 59', 'LAVADO', 'MEDIA', 84.0, 720, '2025',
 'Variedade desenvolvida no próprio Paraná. Equilibrado, com açúcar mascavo, castanhas e um cítrico suave no final.',
 57.90, 250, 70, 3, 3, 3, 'PARCEIRO', 'APROVADO', NOW(6)),
('Santa Rita Lote Memória', 'fazenda-santa-rita-lote-memoria', @faz_santa_rita, 'Bourbon Amarelo', 'HONEY', 'MEDIA', 86.0, 780, '2025',
 'Lote em homenagem a 1975, colhido no talhão mais antigo da fazenda. Caramelo, ameixa e cacau.',
 79.90, 250, 30, 4, 3, 3, 'PARCEIRO', 'PENDENTE_APROVACAO', NOW(6));

SET @cafe_classico   = (SELECT id FROM cafe WHERE slug = 'pingado-classico');
SET @cafe_floral     = (SELECT id FROM cafe WHERE slug = 'mantiqueira-floral');
SET @cafe_cerrado    = (SELECT id FROM cafe WHERE slug = 'cerrado-intenso');
SET @cafe_honey      = (SELECT id FROM cafe WHERE slug = 'chapada-honey');
SET @cafe_fermentado = (SELECT id FROM cafe WHERE slug = 'pedra-grande-fermentado');
SET @cafe_sr_bourbon = (SELECT id FROM cafe WHERE slug = 'fazenda-santa-rita-bourbon-vermelho');
SET @cafe_sr_iapar   = (SELECT id FROM cafe WHERE slug = 'fazenda-santa-rita-iapar-59');
SET @cafe_sr_memoria = (SELECT id FROM cafe WHERE slug = 'fazenda-santa-rita-lote-memoria');

-- Notas de cada café
INSERT INTO cafe_nota_sensorial (cafe_id, nota_sensorial_id)
SELECT @cafe_classico, id FROM nota_sensorial WHERE nome IN ('chocolate', 'caramelo', 'castanhas')
UNION ALL SELECT @cafe_floral, id FROM nota_sensorial WHERE nome IN ('jasmim', 'frutas amarelas', 'mel')
UNION ALL SELECT @cafe_cerrado, id FROM nota_sensorial WHERE nome IN ('chocolate amargo', 'nozes', 'rapadura')
UNION ALL SELECT @cafe_honey, id FROM nota_sensorial WHERE nome IN ('frutas vermelhas', 'mel', 'laranja')
UNION ALL SELECT @cafe_fermentado, id FROM nota_sensorial WHERE nome IN ('frutas tropicais', 'vinho', 'cacau')
UNION ALL SELECT @cafe_sr_bourbon, id FROM nota_sensorial WHERE nome IN ('chocolate', 'caramelo', 'frutas secas')
UNION ALL SELECT @cafe_sr_iapar, id FROM nota_sensorial WHERE nome IN ('açúcar mascavo', 'castanhas', 'laranja')
UNION ALL SELECT @cafe_sr_memoria, id FROM nota_sensorial WHERE nome IN ('caramelo', 'ameixa', 'cacau');

-- Fotos (caminhos relativos: coloque as imagens em /public/images/cafes no front)
INSERT INTO cafe_foto (cafe_id, ordem, url) VALUES
(@cafe_classico, 0, '/images/cafes/pingado-classico.jpg'),
(@cafe_floral, 0, '/images/cafes/mantiqueira-floral.jpg'),
(@cafe_cerrado, 0, '/images/cafes/cerrado-intenso.jpg'),
(@cafe_honey, 0, '/images/cafes/chapada-honey.jpg'),
(@cafe_fermentado, 0, '/images/cafes/pedra-grande-fermentado.jpg'),
(@cafe_sr_bourbon, 0, '/images/cafes/santa-rita-bourbon-vermelho.jpg'),
(@cafe_sr_iapar, 0, '/images/cafes/santa-rita-iapar-59.jpg'),
(@cafe_sr_memoria, 0, '/images/cafes/santa-rita-lote-memoria.jpg');

-- ------------------------------------------------------------ curadorias
INSERT INTO curadoria (mes_referencia, tema, texto_curador, imagem_capa_url, status, publicada_em, criado_em) VALUES
('2026-11', 'Cafés para começar',
 'Se você está trocando o café de mercado pelo especial agora, este é o seu mês. Escolhemos dois cafés doces e encorpados, sem acidez assustadora, para você perceber a diferença logo no primeiro gole. Dica do curador: prove o Clássico sem açúcar antes de decidir se precisa adoçar.',
 '/images/curadorias/2026-11.jpg', 'PUBLICADA', '2026-11-01 08:00:00', NOW(6)),
('2026-12', 'Do Paraná à Chapada',
 'Em dezembro, viajamos do norte do Paraná à Chapada Diamantina. Começamos na Fazenda Santa Rita, que replantou o café depois da geada negra de 1975, passamos pela serra da Mantiqueira e terminamos no sertão alto da Bahia. Três origens, três processos, três jeitos de ser doce.',
 '/images/curadorias/2026-12.jpg', 'PUBLICADA', '2026-12-01 08:00:00', NOW(6));

SET @cur_nov = (SELECT id FROM curadoria WHERE mes_referencia = '2026-11');
SET @cur_dez = (SELECT id FROM curadoria WHERE mes_referencia = '2026-12');

INSERT INTO curadoria_cafe (curadoria_id, cafe_id, ordem) VALUES
(@cur_nov, @cafe_classico, 1),
(@cur_nov, @cafe_cerrado, 2),
(@cur_dez, @cafe_sr_bourbon, 1),
(@cur_dez, @cafe_floral, 2),
(@cur_dez, @cafe_honey, 3);

-- ------------------------------------------------------------ café da semana
INSERT INTO cafe_da_semana (cafe_id, semana_inicio, texto_destaque, criado_em) VALUES
(@cafe_classico, '2026-11-23', 'O café que deu origem ao Pingado: doce, redondo e perfeito para começar.', NOW(6)),
(@cafe_sr_bourbon, '2026-11-30', 'Da terra que resistiu à geada negra: o Bourbon Vermelho da família Moretti.', NOW(6)),
(@cafe_honey, '2026-12-07', 'Doce como mel, literalmente: conheça o processo honey da Chapada Diamantina.', NOW(6));
