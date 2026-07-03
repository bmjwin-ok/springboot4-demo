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
`curl http://localhost:8080/ask?question=hello`

# verify in ubuntu terminal
`curl http://<WSL IP Adress>:8080/ask?question=hello` 
`http <WSL IP Adress>:8080/ask question=="should i adopt a dog or a cat?"`
`http <WSL IP Adress>:8080/ask question=="do you have any neurotic dogs?"`

# install httpie in ubuntu 
`sudo apt install httpie`
` curl --noproxy "*" http://<WSL IP Adress>:8080/ask?question=hello` to all the application.
to resolve the `curl: (6) Could not resolve host:
Add the dns host into proxy setting.

