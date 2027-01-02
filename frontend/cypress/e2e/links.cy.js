describe('Encurtador de links', () => {
  it('cadastra, entra, cria, abre e exclui um link', () => {
    const email = `e2e-${Date.now()}@teste.com`;
    const senha = 'senha-de-teste-123';

    cy.visit('/');
    cy.get('input[name="email"]').type(email);
    cy.get('input[name="senha"]').type(senha);
    cy.contains('button', 'Criar conta').click();
    cy.contains('Conta criada');

    cy.contains('button', 'Entrar').click();
    cy.url().should('include', '/links');
    cy.contains('Nenhum link ainda');

    cy.get('input[name="url"]').type('https://example.com');
    cy.contains('button', 'Encurtar').click();

    cy.get('li a')
      .invoke('attr', 'href')
      .then((href) => {
        cy.request({ url: href, followRedirect: false }).then((resposta) => {
          expect(resposta.status).to.eq(302);
          expect(resposta.headers.location).to.eq('https://example.com');
        });
      });

    cy.wait(2000); // com Kafka, o clique é gravado um pouco depois
    cy.contains('button', 'Ver cliques').click();
    cy.contains('Cliques: 1');

    cy.contains('button', 'Excluir').click(); // o Cypress aceita o confirm sozinho
    cy.contains('Nenhum link ainda');
  });
});
