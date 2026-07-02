## how to create docker
- docker$ ls
docker-compose.yml
docker compose up -d
docker compose ps
# how to compile the project with mvn
mvn clean -DskipTests package
mvn -DskipTests -Pnative native:compile
mvn clean native:compile -X 
# clean project
mvn clean
# install visio studio code build tools for windows compilation
https://visualstudio.microsoft.com/downloads/?q=build+tools

# check the 1.0 response by curl
curl -H"x-dogs-version: 1.0" http:/localhost:8080/dogs
curl -H"x-dogs-version: 1.1" http:/localhost:8080/dogs

