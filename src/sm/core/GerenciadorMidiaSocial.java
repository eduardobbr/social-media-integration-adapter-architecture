package sm.core;

import java.time.Instant;

public interface GerenciadorMidiaSocial {
    Resposta<Publicacao<?>> publicar(Conteudo conteudo);
    Resposta<Publicacao<?>> agendar(Conteudo conteudo, Instant quando);
    Resposta<Boolean> deletar(String idPlataforma);
    Resposta<Estatisticas> estatisticas(String idPlataforma);
    Resposta<Boolean> health();
}
