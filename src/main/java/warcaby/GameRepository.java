package warcaby;

import org.springframework.data.jpa.repository.JpaRepository;

interface GameRepository extends JpaRepository<GameState, Long> {
}
