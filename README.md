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

# for AI practise, this application need to install ollama , suppose your system is windows
paste `irm https://ollama.com/install.ps1 | iex` in the powershell terminal
`ollama run gemma4:26b` to pull the llm
use `ollama list` to list the models
use `/bye` to exit the model
use `Measure-Command { ollama run gemma4:26b "Hello, say hi" }` to check the time of response
add configrations in application.propertis, please refer to the commits.

# verify in powershell terminal
`curl -v http://localhost:8080/ask?question=hello`
`curl -v "http://localhost:8080/askDogAdoption?question=do%20you%20have%20any%20neurotic%20dogs%3F"`

# verify in ubuntu terminal
`curl http://<WSL IP Adress>:8080/ask?question=hello` 
`http <WSL IP Adress>:8080/ask question=="should i adopt a dog or a cat?"`
`http <WSL IP Adress>:8080/ask question=="do you have any neurotic dogs?"`
`http <WSL IP Adress>:8080/ask question=="when could I pickup the dog Prancher(id45) from the Pooch Palace?"`

# install httpie in ubuntu 
`sudo apt install httpie`
` curl --noproxy "*" http://<WSL IP Adress>:8080/ask?question=hello` to all the application.
to resolve the `curl: (6) Could not resolve host:
Add the dns host into proxy setting.

## install pgvector extension in postgresql container
`docker exec -it <img> bash`
`apt-get update`
`apt-get install -y postgresql-15-pgvector`
`exit`
`docker restart <postgres_container_name>`

## update vector store in postgresql
`docker exec -it 4dac33588db9 bash`
`psql -U myuser -d agent`
`DROP TABLE IF EXISTS vector_store CASCADE;`
`agent=# DROP TABLE IF EXISTS vector_store CASCADE;`
`agent=# \q`

#or
`docker exec -it 4dac33588db9 psql -U myuser -d agent -c "DROP TABLE IF EXISTS vector_store CASCADE;"`

# update the vector store in postgresql, run the following command in terminal
docker exec -it postgres psql -U postgres -d agent
