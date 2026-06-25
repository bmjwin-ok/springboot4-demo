## how to create docker
- docker$ ls
docker-compose.yml
docker compose up -d
docker compose ps
# how to compile the project with mvn
mvn clean -DskipTests package
mvn -DskipTests -Pnative native:compile
mvn clean native:compile -X 
