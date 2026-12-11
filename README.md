# XAVi — Xulambs Agência de Viagens

## 📖 Sobre o Projeto

O **XAVi** é um sistema de informação desenvolvido para a agência de viagens *Xulambs Agência de Viagens*, concebido como trabalho prático da disciplina de **Programação Modular** do curso de Bacharelado em Engenharia de Software da PUC Minas (Campus Lourdes), sob orientação do Prof. João Caram.

O sistema tem como objetivo gerenciar o cadastro de clientes, a criação de rotas, voos e bilhetes, bem como a geração de relatórios gerenciais, apoiando as operações comerciais da agência.

## 🎯 Funcionalidades Principais

- Cadastro de clientes (nome, sobrenome e número de registro);
- Cadastro de rotas entre cidades (Belo Horizonte, Fortaleza, Recife, João Pessoa, São Luís e Natal);
- Cadastro de voos associados a rotas e datas específicas;
- Criação de bilhetes compostos por um ou mais voos consecutivos;
- Cálculo automático do preço do bilhete conforme regras de negócio (voos mais caros, adicionais, descontos e acréscimos);
- Políticas diferenciadas de desconto para funcionários, parentes de primeiro grau e clientes fidelizados;
- Geração automática de voos e bilhetes para simulação de cenários;
- Relatórios gerenciais:
  - Dados de clientes e total gasto;
  - Bilhetes vendidos por origem ou destino;
  - Total arrecadado e comissão da agência;
  - Top 5 clientes com maior gasto;
  - Comparativo de vendas entre datas.

## 🛠️ Tecnologias Utilizadas

- **Linguagem:** Java
- **Paradigma:** Programação Orientada a Objetos e Programação Modular
- **Controle de Versão:** Git e GitHub
- **Modelagem:** UML e Cartões CRC

## 📁 Estrutura do Projeto

O projeto foi desenvolvido de forma incremental ao longo de cinco sprints, contemplando:

1. **Sprint 1** — Levantamento de requisitos, identificação de classes e modelagem inicial (CRC e UML);
2. **Sprint 2** — Implementação das classes de domínio (`Cliente`, `Voo`, `Rota`, `Bilhete`) e seus respectivos testes;
3. **Sprint 3** — Integração das funcionalidades principais no menu do aplicativo (`App.java`);
4. **Sprint 4** — Implementação de geradores de voos e bilhetes, políticas de prazo e bilhetes promocionais;
5. **Sprint 5** — Aplicação de políticas diferenciadas de desconto e geração de relatórios finais.

## 🚀 Como Executar

1. Clone o repositório:
   ```bash
   git clone https://github.com/<usuario>/XAVi.git
   ```
2. Acesse o diretório do projeto:
   ```bash
   cd XAVi
   ```
3. Compile os arquivos-fonte:
   ```bash
   javac src/**/*.java -d out
   ```
4. Execute a aplicação:
   ```bash
   java -cp out App
   ```

## 👥 Equipe

Projeto desenvolvido em grupo como parte das atividades avaliativas da disciplina de Programação Modular.

## 📄 Licença

Projeto de caráter acadêmico, desenvolvido exclusivamente para fins educacionais.