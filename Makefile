JAVAC = javac
JAVA  = java
SRC   = src
OUT   = out

CLIENT_FILES = Client
SERVER_FILES = Server Message Block Content Transaction

CLIENT_DEPS = $(addprefix $(SRC)/, $(addsuffix .java,$(CLIENT_FILES)))
SERVER_DEPS = $(addprefix $(SRC)/, $(addsuffix .java,$(SERVER_FILES)))

all: $(OUT)/Client.class $(OUT)/Server.class

$(OUT)/Client.class: $(CLIENT_DEPS)
	$(JAVAC) -d $(OUT) $(CLIENT_DEPS)

$(OUT)/Server.class: $(SERVER_DEPS)
	$(JAVAC) -d $(OUT) $(SERVER_DEPS)

build-client: $(OUT)/Client.class

build-server: $(OUT)/Server.class

run-client: $(OUT)/Client.class
	$(JAVA) -cp $(OUT) Client

run-server: $(OUT)/Server.class
	$(JAVA) -cp $(OUT) Server

clean:
	rm -rf $(OUT)/*
