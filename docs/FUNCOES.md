# Classificação das funções

## Etapa 1 (atual)

| Função | Classificação |
|---|---|
| Detecção de Root (`su -c id`) | IMPLEMENTADA E FUNCIONAL |
| Detecção de Magisk (pacote + `magisk -v`) | IMPLEMENTADA COM LIMITAÇÕES (versão só com Root concedido) |
| Detecção do Shizuku (instalado, serviço, permissão) | IMPLEMENTADA E FUNCIONAL |
| Solicitar permissão Shizuku | IMPLEMENTADA E FUNCIONAL (serviço precisa estar iniciado) |
| Solicitar Root | IMPLEMENTADA E FUNCIONAL (dispara o pedido do Magisk) |
| Estado de compatibilidade | IMPLEMENTADA COM LIMITAÇÕES (regra simples: Root, Shizuku ou nenhum) |
| Info do aparelho (modelo, Android, SoC, núcleos, resolução, DPI, taxas de Hz) | IMPLEMENTADA E FUNCIONAL |
| RAM total/usada/disponível | IMPLEMENTADA E FUNCIONAL |
| Temperatura | IMPLEMENTADA COM LIMITAÇÕES (temperatura da bateria; sensor de CPU depende do aparelho) |
| Abrir Free Fire | IMPLEMENTADA E FUNCIONAL |
| AUTO BOOST / Restaurar original | Botões desativados; chegam na Etapa 2 |

## Próximas etapas

2. AUTO BOOST + restauração (salvar valores originais, aplicar, detectar fim do jogo, restaurar)
3. Display Booster (Hz, resolução, DPI, animações)
4. RAM Booster e Cache Cleaner
5. CPU/Temperatura e Network Booster
6. Touch Booster e Graphics Engine (somente o que o Android expõe oficialmente; senão, perfil orientativo)

## Limites conhecidos (a confirmar no aparelho)

- FPS real do Free Fire não é acessível por API pública; só aparecerá se houver fonte confiável.
- Sensibilidade real do painel de toque depende de parâmetros do fabricante; só será oferecida se existir.
- Gráficos do Free Fire: sem modificar arquivos do jogo, injetar ou burlar antitrapaça.
