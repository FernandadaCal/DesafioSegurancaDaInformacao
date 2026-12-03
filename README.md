# Missão - Criptoanálise

Inicialmente, a partir da mensagem enviada pelo agente Brasília, foi possível identificar que o algoritmo utilizado era o AES de 128 bits, no modo CBC, com PKCS5Padding. Também foi possível identificar a semente da chave (SKYWALKER2019) e o gerador de números pseudoaleatórios utilizado (SHA1PRNG).

Como já tinha as informações necessárias para gerar a chave criptográfica, precisava descobrir apenas o IV, que, segundo o relatório, era composto exclusivamente por caracteres numéricos em ASCII.

Considerando que o AES utiliza blocos de 16 bytes, testar todas as combinações possíveis do IV resultaria em 10¹⁶ possibilidades. Porém, como no modo CBC o IV interfere diretamente apenas na decriptação do primeiro bloco, consegui recuperar o restante do texto utilizando inicialmente um IV zerado.

A partir do texto recuperado, foi possível deduzir o início da frase e, utilizando a operação XOR, determinar os primeiros 10 caracteres do IV. Dessa forma, reduzi o número de possibilidades e utilizei a técnica de força bruta para testar as combinações dos 6 caracteres restantes.

Por fim, realizei a decriptação completa e verifiquei se o texto obtido continha o trecho informado pelo setor de investigação.

## Como executar

Compilar o programa:

`javac Missao.java`

Executar passando a semente da chave, o texto plano parcial e o criptograma hexadecimal, respectivamente:

`java Missao "SKYWALKER2019" "Star Wars: Episode" "<criptograma>"`

Ao encontrar uma combinação válida, o programa imprime o IV correspondente ao código secreto e o texto plano decriptado.