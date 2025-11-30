# Resumo da Refatoração - Tema "Carros"

## Mapeamento de Entidades

| Anterior | Novo | Descrição |
|----------|------|-----------|
| `Categoria` | `Marca` | Marcas de carros (Toyota, Honda, Ford, etc.) |
| `Produto` | `Carro` | Modelos de carros específicos |
| `Usuario` | `Usuario` | Mantido para autenticação |

## Arquivos Renomeados

### Models
- `Categoria.java` → `Marca.java`
- `Produto.java` → `Carro.java`

### DTOs
- `CategoriaDTO.java` → `MarcaDTO.java`
- `ProdutoDTO.java` → `CarroDTO.java`
- `ProdutoFormPageDTO.java` → `CarroFormPageDTO.java`
- `ProdutoListPageDTO.java` → `CarroListPageDTO.java`

### Repositories
- `CategoriaRepository.java` → `MarcaRepository.java`
- `ProdutoRepository.java` → `CarroRepository.java`

### Services
- `CategoriaService.java` → `MarcaService.java`
- `ProdutoService.java` → `CarroService.java`
- `CategoryHasProductsException.java` → `MarcaHasCarrosException.java`

### Controllers
- `CategoriaController.java` → `MarcaController.java` (mapeado em `/marcas`)
- `ProdutoController.java` → `CarroController.java` (mapeado em `/carros`)

### Templates
- `templates/categorias/` → `templates/marcas/`
- `templates/produtos/` → `templates/carros/`

## Mudanças em Propriedades

### Model Marca (anterior: Categoria)
- `produtos` → `carros` (relacionamento)

### Model Carro (anterior: Produto)
- `nome` → `modelo`
- `categoria` → `marca` (relacionamento)

### DTO MarcaDTO
- `quantidadeProdutos` → `quantidadeCarros`

### DTO CarroDTO
- `nome` → `modelo`
- `categoriaId` → `marcaId`
- `nomeCategoria` → `nomeMarca`

### CarroListPageDTO
- `paginaDeProdutos` → `paginaDeCarros`
- `nome` → `modelo`
- `categoriaId` → `marcaId`
- `nomeCategoriaFiltro` → `nomeMarcaFiltro`
- `categorias` → `marcas`

### CarroFormPageDTO
- `produtoDTO` → `carroDTO`
- `categorias` → `marcas`

### Endpoints
- `/categorias/*` → `/marcas/*`
- `/produtos/*` → `/carros/*`

## Templates HTML
- **home.html**: Atualizado com novo branding "Carros Vrum"
- **login.html**: Atualizado com novo branding e imagem de carro
- **usuario-form.html**: Atualizado com novo branding
- **marcas/listar.html**: Refatorado para listar marcas
- **marcas/formulario.html**: Refatorado para gerenciar marcas
- **carros/listar.html**: Refatorado para listar carros com filtro por marca e modelo
- **carros/formulario.html**: Refatorado para gerenciar carros

## Banco de Dados (Migrations)
- Tabela `categoria` → `marca`
- Tabela `produto` → `carro`
- Coluna `categoria_id` → `marca_id`
- Coluna `nome` (Produto) → `modelo` (Carro)
- Constraint `fk_categoria` → `fk_marca`

## Application Properties
- `spring.application.name`: AtelieDebs → CarrosVrum
- `spring.datasource.url`: .../atelieDebs → .../carrosVrum
- `spring.flyway.locations`: corrido de `dc/migration` para `db/migration`

## Navegação
A navegação foi atualizada em todos os templates:
- Links de "Produtos" → "Carros"
- Links de "Categorias" → "Marcas"
- Marca "Ateliê da Débs" → "Carros Vrum"

## Recursos Mantidos
- Sistema de autenticação (Usuario, Login, Registro)
- Validações de dados
- Paginação
- Filtros e busca
- Mascara de preço em moeda brasileira
- Layout responsivo com Bootstrap
- Segurança Spring Security

## Dados de Exemplo
O script de migração V1 agora insere:
- **Marcas**: Toyota, Honda, Ford
- **Carros**: Corolla (Toyota), Civic (Honda)
