package initialization;

class XFactor {
    Actor[] actors;

    public XFactor(int numberOfActors, Actor...actors) {
        this.actors = actors;
    }

    public void surpriseUs(){
        for (Actor actor : actors){
            actor.performing();
        }
    }
}

